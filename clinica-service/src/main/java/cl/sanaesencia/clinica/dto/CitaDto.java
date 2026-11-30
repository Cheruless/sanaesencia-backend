package cl.sanaesencia.clinica.dto;

import cl.sanaesencia.clinica.dominio.EstadoCita;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Vista de una cita agendada.
 */
public record CitaDto(
        UUID id,
        UUID especialistaId,
        String especialistaNombre,
        Long especialidadId,
        String especialidadNombre,
        LocalDate fecha,
        String hora,
        String horaFin,
        int duracionMinutos,
        Long precio,
        String notas,
        EstadoCita estado
) {
}
