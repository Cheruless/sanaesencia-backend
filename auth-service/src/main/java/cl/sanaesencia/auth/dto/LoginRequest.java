package cl.sanaesencia.auth.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Credenciales de inicio de sesión: RUT y contraseña.
 */
public record LoginRequest(
        long runNumero,
        @NotBlank String runDv,
        @NotBlank String password
) {
}
