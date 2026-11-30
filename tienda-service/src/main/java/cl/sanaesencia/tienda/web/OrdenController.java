package cl.sanaesencia.tienda.web;

import cl.sanaesencia.common.seguridad.UsuarioAutenticado;
import cl.sanaesencia.tienda.dto.OrdenDto;
import cl.sanaesencia.tienda.servicio.OrdenService;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Checkout y órdenes del paciente autenticado (el id viene del JWT).
 */
@RestController
public class OrdenController {

    private final OrdenService ordenService;

    public OrdenController(OrdenService ordenService) {
        this.ordenService = ordenService;
    }

    @PostMapping("/checkout")
    public OrdenDto checkout() {
        return ordenService.checkout(UsuarioAutenticado.pacienteId());
    }

    @PostMapping("/ordenes/{id}/pagar")
    public OrdenDto pagar(@PathVariable UUID id) {
        return ordenService.pagar(UsuarioAutenticado.pacienteId(), id);
    }

    @GetMapping("/ordenes")
    public List<OrdenDto> listar() {
        return ordenService.listar(UsuarioAutenticado.pacienteId());
    }

    @GetMapping("/ordenes/{id}")
    public OrdenDto detalle(@PathVariable UUID id) {
        return ordenService.detalle(UsuarioAutenticado.pacienteId(), id);
    }
}
