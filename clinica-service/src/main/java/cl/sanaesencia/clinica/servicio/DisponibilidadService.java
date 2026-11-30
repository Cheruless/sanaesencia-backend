package cl.sanaesencia.clinica.servicio;

import cl.sanaesencia.clinica.dominio.Cita;
import cl.sanaesencia.clinica.dominio.Especialidad;
import cl.sanaesencia.clinica.dominio.Especialista;
import cl.sanaesencia.clinica.dominio.EstadoCita;
import cl.sanaesencia.clinica.dto.BloqueDto;
import cl.sanaesencia.clinica.dto.DisponibilidadDto;
import cl.sanaesencia.clinica.repositorio.CitaRepository;
import cl.sanaesencia.clinica.repositorio.EspecialidadRepository;
import cl.sanaesencia.clinica.repositorio.EspecialistaRepository;
import cl.sanaesencia.common.error.RecursoNoEncontradoException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Calcula los bloques de atención de un especialista para una fecha,
 * considerando sus días de atención, la duración de la sesión y las citas ya agendadas.
 */
@Service
public class DisponibilidadService {

    // Jornada fija de atención: 09:00 a 18:00 con bloques de 30 minutos (18 bloques).
    private static final LocalTime INICIO_JORNADA = LocalTime.of(9, 0);
    private static final LocalTime FIN_JORNADA = LocalTime.of(18, 0);
    private static final int MINUTOS_POR_BLOQUE = 30;
    private static final int TOTAL_BLOQUES = 18;
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");

    private final EspecialistaRepository especialistaRepository;
    private final EspecialidadRepository especialidadRepository;
    private final CitaRepository citaRepository;

    public DisponibilidadService(EspecialistaRepository especialistaRepository,
                                 EspecialidadRepository especialidadRepository,
                                 CitaRepository citaRepository) {
        this.especialistaRepository = especialistaRepository;
        this.especialidadRepository = especialidadRepository;
        this.citaRepository = citaRepository;
    }

    /**
     * Devuelve los 18 bloques del día (09:00 a 17:30) con su flag de disponibilidad.
     * Un bloque es disponible si el especialista atiende ese día, la sesión completa
     * cabe dentro de la jornada y no se solapa con citas activas.
     */
    @Transactional(readOnly = true)
    public DisponibilidadDto calcular(UUID especialistaId, LocalDate fecha, Long especialidadId) {
        Especialista especialista = especialistaRepository.findById(especialistaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Especialista no existe"));
        Especialidad especialidad = especialidadRepository.findById(especialidadId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Especialidad no existe"));

        int duracionSesion = especialidad.getBloquesPorSesion() * MINUTOS_POR_BLOQUE;
        boolean atiendeEseDia = especialista.getDiasAtencion().contains(fecha.getDayOfWeek().getValue());

        LocalDateTime desde = fecha.atStartOfDay();
        LocalDateTime hasta = fecha.plusDays(1).atStartOfDay();
        List<Cita> citasActivas = citaRepository
                .findByEspecialistaIdAndInicioBetween(especialistaId, desde, hasta).stream()
                .filter(c -> c.getEstado() != EstadoCita.CANCELADA)
                .toList();

        List<BloqueDto> bloques = new ArrayList<>();
        for (int i = 0; i < TOTAL_BLOQUES; i++) {
            LocalTime horaInicio = INICIO_JORNADA.plusMinutes((long) i * MINUTOS_POR_BLOQUE);
            LocalTime horaFin = horaInicio.plusMinutes(MINUTOS_POR_BLOQUE);
            LocalDateTime inicioBloque = fecha.atTime(horaInicio);

            boolean cabeEnJornada = !horaInicio.plusMinutes(duracionSesion).isAfter(FIN_JORNADA);
            boolean sinSolape = !solapa(inicioBloque, duracionSesion, citasActivas);
            boolean disponible = atiendeEseDia && cabeEnJornada && sinSolape;

            bloques.add(new BloqueDto(
                    horaInicio.format(FORMATO_HORA),
                    horaFin.format(FORMATO_HORA),
                    disponible));
        }
        return new DisponibilidadDto(especialistaId, fecha, especialidadId, bloques);
    }

    /** Indica si la sesión [inicio, inicio + duracion) se solapa con alguna cita existente. */
    private boolean solapa(LocalDateTime inicio, int duracionMinutos, List<Cita> citas) {
        LocalDateTime fin = inicio.plusMinutes(duracionMinutos);
        for (Cita cita : citas) {
            LocalDateTime inicioCita = cita.getInicio();
            LocalDateTime finCita = cita.getInicio().plusMinutes(cita.getDuracionMinutos());
            if (inicio.isBefore(finCita) && inicioCita.isBefore(fin)) {
                return true;
            }
        }
        return false;
    }
}
