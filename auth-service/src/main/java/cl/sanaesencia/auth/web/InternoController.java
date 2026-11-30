package cl.sanaesencia.auth.web;

import cl.sanaesencia.auth.dto.PacienteDto;
import cl.sanaesencia.auth.servicio.AuthService;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Consultas internas entre microservicios. No es público: requiere JWT
 * (por ejemplo el token que reenvía clinica-service).
 */
@RestController
@RequestMapping("/interno")
public class InternoController {

    private final AuthService authService;

    public InternoController(AuthService authService) {
        this.authService = authService;
    }

    /** Datos básicos de un paciente para otros servicios. */
    @GetMapping("/pacientes/{id}")
    public InternoPacienteResponse verificarPaciente(@PathVariable UUID id) {
        PacienteDto paciente = authService.verificarPaciente(id);
        String nombreCompleto = (paciente.primerNombre()
                + (paciente.segundoNombre() != null ? " " + paciente.segundoNombre() : "")
                + " " + paciente.apellidoPaterno()
                + " " + paciente.apellidoMaterno()).trim();
        return new InternoPacienteResponse(paciente.id(), nombreCompleto, paciente.email());
    }

    /** Respuesta mínima de verificación inter-servicios. */
    public record InternoPacienteResponse(UUID id, String nombreCompleto, String email) {
    }
}
