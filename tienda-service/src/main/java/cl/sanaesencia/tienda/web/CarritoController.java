package cl.sanaesencia.tienda.web;

import cl.sanaesencia.common.seguridad.UsuarioAutenticado;
import cl.sanaesencia.tienda.dto.AgregarItemRequest;
import cl.sanaesencia.tienda.dto.CambiarCantidadRequest;
import cl.sanaesencia.tienda.dto.CarritoDto;
import cl.sanaesencia.tienda.servicio.CarritoService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Carrito del paciente autenticado (el id viene del JWT).
 */
@RestController
@RequestMapping("/carrito")
public class CarritoController {

    private final CarritoService carritoService;

    public CarritoController(CarritoService carritoService) {
        this.carritoService = carritoService;
    }

    @GetMapping
    public CarritoDto ver() {
        return carritoService.ver(UsuarioAutenticado.pacienteId());
    }

    @PostMapping("/items")
    public CarritoDto agregar(@Valid @RequestBody AgregarItemRequest request) {
        return carritoService.agregar(UsuarioAutenticado.pacienteId(), request);
    }

    @PatchMapping("/items/{id}")
    public CarritoDto cambiarCantidad(@PathVariable UUID id,
                                      @Valid @RequestBody CambiarCantidadRequest request) {
        return carritoService.cambiarCantidad(UsuarioAutenticado.pacienteId(), id, request.cantidad());
    }

    @DeleteMapping("/items/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable UUID id) {
        carritoService.eliminar(UsuarioAutenticado.pacienteId(), id);
    }
}
