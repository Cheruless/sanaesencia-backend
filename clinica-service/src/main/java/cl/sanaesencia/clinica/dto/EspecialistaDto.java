package cl.sanaesencia.clinica.dto;

import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Vista de un especialista con sus especialidades y días de atención.
 */
public record EspecialistaDto(
        UUID id,
        String nombreCompleto,
        String descripcion,
        String email,
        String telefono,
        String imagenUrl,
        Set<Integer> diasAtencion,
        List<EspecialidadDto> especialidades
) {
}
