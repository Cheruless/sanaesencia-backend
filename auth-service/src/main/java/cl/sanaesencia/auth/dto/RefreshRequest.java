package cl.sanaesencia.auth.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Refresh token enviado para renovar la sesión o cerrarla.
 */
public record RefreshRequest(
        @NotBlank String refreshToken
) {
}
