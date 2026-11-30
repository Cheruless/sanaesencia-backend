package cl.sanaesencia.common.error;

/**
 * Cuerpo estándar de las respuestas de error: { code, message, details }.
 */
public record ErrorResponse(String code, String message, String details) {
}
