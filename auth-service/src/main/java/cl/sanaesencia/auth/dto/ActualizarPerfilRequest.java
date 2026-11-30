package cl.sanaesencia.auth.dto;

import java.time.LocalDate;

/**
 * Campos editables del perfil. Los nulos se dejan sin cambios.
 */
public record ActualizarPerfilRequest(
        String primerNombre,
        String segundoNombre,
        String apellidoPaterno,
        String apellidoMaterno,
        String email,
        String telefono,
        LocalDate fechaNacimiento,
        String direccion
) {
}
