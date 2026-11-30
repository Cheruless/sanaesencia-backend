package cl.sanaesencia.auth.dto;

import cl.sanaesencia.auth.dominio.Paciente;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Vista pública de un paciente (sin datos sensibles como la contraseña).
 */
public record PacienteDto(
        UUID id,
        long runNumero,
        String runDv,
        String email,
        String primerNombre,
        String segundoNombre,
        String apellidoPaterno,
        String apellidoMaterno,
        String telefono,
        LocalDate fechaNacimiento,
        String direccion,
        String fotoUrl
) {

    /** Construye el DTO desde la entidad. */
    public static PacienteDto desde(Paciente paciente) {
        return new PacienteDto(
                paciente.getId(),
                paciente.getRunNumero(),
                paciente.getRunDv(),
                paciente.getEmail(),
                paciente.getPrimerNombre(),
                paciente.getSegundoNombre(),
                paciente.getApellidoPaterno(),
                paciente.getApellidoMaterno(),
                paciente.getTelefono(),
                paciente.getFechaNacimiento(),
                paciente.getDireccion(),
                paciente.getFotoUrl()
        );
    }
}
