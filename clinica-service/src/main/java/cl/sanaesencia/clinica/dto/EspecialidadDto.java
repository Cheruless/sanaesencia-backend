package cl.sanaesencia.clinica.dto;

/**
 * Vista de una especialidad médica.
 */
public record EspecialidadDto(
        Long id,
        String codigo,
        String nombre,
        String descripcion,
        Long precioBase,
        int bloquesPorSesion,
        int duracionBloqueMin
) {
}
