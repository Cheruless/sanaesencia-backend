package cl.sanaesencia.clinica.dto;

/**
 * Bloque de 30 minutos de la jornada de atención.
 * disponible indica si una sesión puede iniciar en horaInicio.
 */
public record BloqueDto(
        String horaInicio,
        String horaFin,
        boolean disponible
) {
}
