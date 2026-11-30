package cl.sanaesencia.clinica.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Datos para crear una cita. La hora se indica en formato "HH:mm".
 */
public record CrearCitaRequest(
        @NotNull UUID especialistaId,
        @NotNull Long especialidadId,
        @NotNull LocalDate fecha,
        @NotBlank String hora,
        String notas
) {
}
