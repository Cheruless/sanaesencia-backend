package cl.sanaesencia.clinica.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Disponibilidad de un especialista para una fecha y especialidad dadas.
 */
public record DisponibilidadDto(
        UUID especialistaId,
        LocalDate fecha,
        Long especialidadId,
        List<BloqueDto> bloques
) {
}
