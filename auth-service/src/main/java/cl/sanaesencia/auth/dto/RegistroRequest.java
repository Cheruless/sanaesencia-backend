package cl.sanaesencia.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/**
 * Datos para registrar un nuevo paciente.
 */
public record RegistroRequest(
        long runNumero,
        @NotBlank String runDv,
        @NotBlank @Email String email,
        @Size(min = 4) String password,
        @NotBlank String primerNombre,
        String segundoNombre,
        @NotBlank String apellidoPaterno,
        @NotBlank String apellidoMaterno,
        @NotBlank String telefono,
        LocalDate fechaNacimiento,
        String direccion
) {
}
