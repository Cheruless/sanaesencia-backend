package cl.sanaesencia.clinica.servicio;

import cl.sanaesencia.clinica.dominio.Cita;
import cl.sanaesencia.clinica.dominio.Especialidad;
import cl.sanaesencia.clinica.dominio.Especialista;
import cl.sanaesencia.clinica.dominio.EstadoCita;
import cl.sanaesencia.clinica.dto.BloqueDto;
import cl.sanaesencia.clinica.dto.CitaDto;
import cl.sanaesencia.clinica.dto.CrearCitaRequest;
import cl.sanaesencia.clinica.dto.DisponibilidadDto;
import cl.sanaesencia.clinica.repositorio.CitaRepository;
import cl.sanaesencia.clinica.repositorio.EspecialidadRepository;
import cl.sanaesencia.clinica.repositorio.EspecialistaRepository;
import cl.sanaesencia.common.error.ConflictoException;
import cl.sanaesencia.common.error.DatosInvalidosException;
import cl.sanaesencia.common.error.NoAutorizadoException;
import cl.sanaesencia.common.error.RecursoNoEncontradoException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Reglas de negocio de las citas: creación, consulta y transiciones de estado.
 * Cada paciente solo puede operar sus propias citas.
 */
@Service
public class CitaService {

    private static final int MINUTOS_POR_BLOQUE = 30;
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");

    private final CitaRepository citaRepository;
    private final EspecialistaRepository especialistaRepository;
    private final EspecialidadRepository especialidadRepository;
    private final AuthCliente authCliente;
    private final DisponibilidadService disponibilidadService;

    public CitaService(CitaRepository citaRepository,
                       EspecialistaRepository especialistaRepository,
                       EspecialidadRepository especialidadRepository,
                       AuthCliente authCliente,
                       DisponibilidadService disponibilidadService) {
        this.citaRepository = citaRepository;
        this.especialistaRepository = especialistaRepository;
        this.especialidadRepository = especialidadRepository;
        this.authCliente = authCliente;
        this.disponibilidadService = disponibilidadService;
    }

    /**
     * Crea una cita en estado PENDIENTE. Valida paciente, especialista,
     * disponibilidad del bloque y solapes (constraint de Postgres).
     */
    @Transactional
    public CitaDto crear(UUID pacienteId, CrearCitaRequest request, String tokenAuth) {
        authCliente.verificarPaciente(pacienteId, tokenAuth);

        Especialista especialista = especialistaRepository.findById(request.especialistaId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Especialista no existe"));
        if (!especialista.isActivo()) {
            throw new DatosInvalidosException("El especialista no está disponible");
        }
        Especialidad especialidad = especialidadRepository.findById(request.especialidadId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Especialidad no existe"));
        boolean atiendeEspecialidad = especialista.getEspecialidades().stream()
                .anyMatch(e -> e.getId().equals(especialidad.getId()));
        if (!atiendeEspecialidad) {
            throw new DatosInvalidosException("El especialista no atiende la especialidad solicitada");
        }

        LocalTime hora = parsearHora(request.hora());
        DisponibilidadDto disponibilidad = disponibilidadService.calcular(
                request.especialistaId(), request.fecha(), request.especialidadId());
        BloqueDto bloque = disponibilidad.bloques().stream()
                .filter(b -> LocalTime.parse(b.horaInicio(), FORMATO_HORA).equals(hora))
                .findFirst()
                .orElseThrow(() -> new DatosInvalidosException(
                        "La hora indicada está fuera de la jornada de atención"));
        if (!bloque.disponible()) {
            throw new ConflictoException("CITA_SOLAPADA", "El horario seleccionado no está disponible");
        }

        Cita cita = new Cita();
        cita.setPacienteId(pacienteId);
        cita.setEspecialista(especialista);
        cita.setEspecialidad(especialidad);
        cita.setInicio(request.fecha().atTime(hora));
        cita.setDuracionMinutos(especialidad.getBloquesPorSesion() * MINUTOS_POR_BLOQUE);
        cita.setPrecio(especialidad.getPrecioBase());
        cita.setNotas(request.notas());
        cita.setEstado(EstadoCita.PENDIENTE);

        try {
            citaRepository.saveAndFlush(cita);
        } catch (DataIntegrityViolationException ex) {
            // La constraint cita_sin_solapamiento de Postgres rechaza el INSERT.
            throw new ConflictoException("CITA_SOLAPADA", "El horario ya está ocupado por otra cita");
        }
        return aDto(cita);
    }

    /** Lista las citas del paciente con filtros opcionales de estado y rango de fechas. */
    @Transactional(readOnly = true)
    public List<CitaDto> listar(UUID pacienteId, String estado, LocalDate desde, LocalDate hasta) {
        List<Cita> citas = (estado != null && !estado.isBlank())
                ? citaRepository.findByPacienteIdAndEstadoOrderByInicioDesc(pacienteId, parseEstado(estado))
                : citaRepository.findByPacienteIdOrderByInicioDesc(pacienteId);
        return citas.stream()
                .filter(c -> desde == null || !c.getInicio().toLocalDate().isBefore(desde))
                .filter(c -> hasta == null || !c.getInicio().toLocalDate().isAfter(hasta))
                .map(this::aDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public CitaDto detalle(UUID pacienteId, UUID citaId) {
        return aDto(buscarCitaPropia(pacienteId, citaId));
    }

    /** PENDIENTE → CONFIRMADA. */
    @Transactional
    public CitaDto confirmarPago(UUID pacienteId, UUID citaId) {
        Cita cita = buscarCitaPropia(pacienteId, citaId);
        if (cita.getEstado() != EstadoCita.PENDIENTE) {
            throw new DatosInvalidosException("Solo se puede confirmar el pago de una cita PENDIENTE");
        }
        cita.setEstado(EstadoCita.CONFIRMADA);
        citaRepository.save(cita);
        return aDto(cita);
    }

    /** PENDIENTE o CONFIRMADA → CANCELADA. */
    @Transactional
    public CitaDto cancelar(UUID pacienteId, UUID citaId) {
        Cita cita = buscarCitaPropia(pacienteId, citaId);
        if (cita.getEstado() != EstadoCita.PENDIENTE && cita.getEstado() != EstadoCita.CONFIRMADA) {
            throw new DatosInvalidosException("Solo se pueden cancelar citas PENDIENTES o CONFIRMADAS");
        }
        cita.setEstado(EstadoCita.CANCELADA);
        citaRepository.save(cita);
        return aDto(cita);
    }

    /** CONFIRMADA → REALIZADA. */
    @Transactional
    public CitaDto realizar(UUID pacienteId, UUID citaId) {
        Cita cita = buscarCitaPropia(pacienteId, citaId);
        if (cita.getEstado() != EstadoCita.CONFIRMADA) {
            throw new DatosInvalidosException("Solo se pueden realizar citas CONFIRMADAS");
        }
        cita.setEstado(EstadoCita.REALIZADA);
        citaRepository.save(cita);
        return aDto(cita);
    }

    /** La cita debe existir y pertenecer al paciente autenticado. */
    private Cita buscarCitaPropia(UUID pacienteId, UUID citaId) {
        Cita cita = citaRepository.findById(citaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cita no existe"));
        if (!cita.getPacienteId().equals(pacienteId)) {
            throw new NoAutorizadoException("NO_PROPIETARIO",
                    "La cita no pertenece al paciente autenticado", 403);
        }
        return cita;
    }

    private EstadoCita parseEstado(String estado) {
        try {
            return EstadoCita.valueOf(estado.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new DatosInvalidosException("Estado inválido: " + estado);
        }
    }

    private LocalTime parsearHora(String hora) {
        try {
            return LocalTime.parse(hora, FORMATO_HORA);
        } catch (DateTimeParseException ex) {
            throw new DatosInvalidosException("La hora debe tener formato HH:mm");
        }
    }

    private CitaDto aDto(Cita cita) {
        LocalTime horaInicio = cita.getInicio().toLocalTime();
        LocalTime horaFin = horaInicio.plusMinutes(cita.getDuracionMinutos());
        Especialista especialista = cita.getEspecialista();
        Especialidad especialidad = cita.getEspecialidad();
        return new CitaDto(
                cita.getId(),
                especialista.getId(),
                especialista.getNombreCompleto(),
                especialidad.getId(),
                especialidad.getNombre(),
                cita.getInicio().toLocalDate(),
                horaInicio.format(FORMATO_HORA),
                horaFin.format(FORMATO_HORA),
                cita.getDuracionMinutos(),
                cita.getPrecio(),
                cita.getNotas(),
                cita.getEstado());
    }
}
