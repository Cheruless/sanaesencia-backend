package cl.sanaesencia.auth.dto;

/**
 * Respuesta exitosa de autenticación: tokens y datos del paciente.
 */
public record AuthResponse(
        String accessToken,
        String refreshToken,
        PacienteDto paciente
) {
}
