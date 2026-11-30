package cl.sanaesencia.clinica.web;

import cl.sanaesencia.clinica.dto.CitaDto;
import cl.sanaesencia.clinica.dto.CrearCitaRequest;
import cl.sanaesencia.clinica.servicio.CitaService;
import cl.sanaesencia.common.seguridad.UsuarioAutenticado;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Operaciones de citas del paciente autenticado (id tomado del JWT).
 */
@RestController
@RequestMapping("/citas")
public class CitaController {

    private final CitaService citaService;

    public CitaController(CitaService citaService) {
        this.citaService = citaService;
    }

    @PostMapping
    public CitaDto crear(@Valid @RequestBody CrearCitaRequest request,
                         @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        return citaService.crear(UsuarioAutenticado.pacienteId(), request, authorization);
    }

    @GetMapping
    public List<CitaDto> listar(@RequestParam(required = false) String estado,
                                @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                                LocalDate desde,
                                @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                                LocalDate hasta) {
        return citaService.listar(UsuarioAutenticado.pacienteId(), estado, desde, hasta);
    }

    @GetMapping("/{id}")
    public CitaDto detalle(@PathVariable UUID id) {
        return citaService.detalle(UsuarioAutenticado.pacienteId(), id);
    }

    @PostMapping("/{id}/confirmar-pago")
    public CitaDto confirmarPago(@PathVariable UUID id) {
        return citaService.confirmarPago(UsuarioAutenticado.pacienteId(), id);
    }

    @PostMapping("/{id}/cancelar")
    public CitaDto cancelar(@PathVariable UUID id) {
        return citaService.cancelar(UsuarioAutenticado.pacienteId(), id);
    }

    @PostMapping("/{id}/realizar")
    public CitaDto realizar(@PathVariable UUID id) {
        return citaService.realizar(UsuarioAutenticado.pacienteId(), id);
    }
}
