package cl.sanaesencia.clinica;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import cl.sanaesencia.clinica.dominio.Cita;
import cl.sanaesencia.clinica.dominio.Especialidad;
import cl.sanaesencia.clinica.dominio.Especialista;
import cl.sanaesencia.clinica.dominio.EstadoCita;
import cl.sanaesencia.clinica.dto.BloqueDto;
import cl.sanaesencia.clinica.dto.DisponibilidadDto;
import cl.sanaesencia.clinica.repositorio.CitaRepository;
import cl.sanaesencia.clinica.repositorio.EspecialidadRepository;
import cl.sanaesencia.clinica.repositorio.EspecialistaRepository;
import cl.sanaesencia.clinica.servicio.DisponibilidadService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests unitarios de la disponibilidad de agenda (sin Spring ni base de datos).
 */
@ExtendWith(MockitoExtension.class)
class DisponibilidadServiceTest {

    private static final UUID ID_ESPECIALISTA = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final Long ID_ESPECIALIDAD = 1L;

    @Mock
    private EspecialistaRepository especialistaRepository;

    @Mock
    private EspecialidadRepository especialidadRepository;

    @Mock
    private CitaRepository citaRepository;

    @InjectMocks
    private DisponibilidadService disponibilidadService;

    private LocalDate fecha;

    @BeforeEach
    void preparar() {
        // Fecha arbitraria; el día ISO se usa para configurar la atención.
        fecha = LocalDate.of(2026, 3, 2);
    }

    @Test
    void calculaDieciochoBloquesDeTreintaMinutos() {
        prepararEspecialista(Set.of(fecha.getDayOfWeek().getValue()));
        prepararEspecialidad(1);
        prepararCitas(List.of());

        DisponibilidadDto dto = disponibilidadService.calcular(ID_ESPECIALISTA, fecha, ID_ESPECIALIDAD);

        assertThat(dto.bloques()).hasSize(18);
        assertThat(dto.bloques().get(0).horaInicio()).isEqualTo("09:00");
        assertThat(dto.bloques().get(0).horaFin()).isEqualTo("09:30");
        assertThat(dto.bloques().get(17).horaInicio()).isEqualTo("17:30");
        assertThat(dto.bloques().get(17).horaFin()).isEqualTo("18:00");
        assertThat(dto.bloques()).allMatch(BloqueDto::disponible);
    }

    @Test
    void bloqueConCitaActivaNoEstaDisponible() {
        prepararEspecialista(Set.of(fecha.getDayOfWeek().getValue()));
        prepararEspecialidad(1);
        prepararCitas(List.of(citaEn(LocalTime.of(10, 0), 30, EstadoCita.CONFIRMADA)));

        DisponibilidadDto dto = disponibilidadService.calcular(ID_ESPECIALISTA, fecha, ID_ESPECIALIDAD);

        assertThat(bloque(dto, "10:00").disponible()).isFalse();
        assertThat(bloque(dto, "09:30").disponible()).isTrue();
        assertThat(bloque(dto, "10:30").disponible()).isTrue();
    }

    @Test
    void sesionDeDosBloquesNoPuedeEmpezarALas1730() {
        prepararEspecialista(Set.of(fecha.getDayOfWeek().getValue()));
        prepararEspecialidad(2);
        prepararCitas(List.of());

        DisponibilidadDto dto = disponibilidadService.calcular(ID_ESPECIALISTA, fecha, ID_ESPECIALIDAD);

        // Una sesión de 60 min puede iniciar hasta las 17:00 (termina a las 18:00).
        assertThat(bloque(dto, "17:00").disponible()).isTrue();
        assertThat(bloque(dto, "17:30").disponible()).isFalse();
    }

    @Test
    void siNoAtiendeEseDiaTodosLosBloquesEstanIndisponibles() {
        int dia = fecha.getDayOfWeek().getValue();
        int otroDia = dia == 7 ? 1 : dia + 1;
        prepararEspecialista(Set.of(otroDia));
        prepararEspecialidad(1);
        prepararCitas(List.of());

        DisponibilidadDto dto = disponibilidadService.calcular(ID_ESPECIALISTA, fecha, ID_ESPECIALIDAD);

        assertThat(dto.bloques()).hasSize(18);
        assertThat(dto.bloques()).noneMatch(BloqueDto::disponible);
    }

    private void prepararEspecialista(Set<Integer> diasAtencion) {
        Especialista especialista = new Especialista();
        especialista.setId(ID_ESPECIALISTA);
        especialista.setDiasAtencion(new HashSet<>(diasAtencion));
        when(especialistaRepository.findById(ID_ESPECIALISTA)).thenReturn(Optional.of(especialista));
    }

    private void prepararEspecialidad(int bloquesPorSesion) {
        Especialidad especialidad = new Especialidad();
        especialidad.setId(ID_ESPECIALIDAD);
        especialidad.setBloquesPorSesion(bloquesPorSesion);
        when(especialidadRepository.findById(ID_ESPECIALIDAD)).thenReturn(Optional.of(especialidad));
    }

    private void prepararCitas(List<Cita> citas) {
        when(citaRepository.findByEspecialistaIdAndInicioBetween(
                eq(ID_ESPECIALISTA), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(citas);
    }

    private Cita citaEn(LocalTime hora, int duracionMinutos, EstadoCita estado) {
        Cita cita = new Cita();
        cita.setInicio(fecha.atTime(hora));
        cita.setDuracionMinutos(duracionMinutos);
        cita.setEstado(estado);
        return cita;
    }

    private BloqueDto bloque(DisponibilidadDto dto, String horaInicio) {
        return dto.bloques().stream()
                .filter(b -> b.horaInicio().equals(horaInicio))
                .findFirst()
                .orElseThrow();
    }
}
