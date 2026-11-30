package cl.sanaesencia.tienda.web;

import cl.sanaesencia.tienda.dto.ProductoDto;
import cl.sanaesencia.tienda.servicio.ProductoService;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Catálogo de productos. Accesible a cualquier paciente autenticado.
 */
@RestController
@RequestMapping("/productos")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    public List<ProductoDto> listar(@RequestParam(required = false) String categoria) {
        return productoService.listar(categoria);
    }

    @GetMapping("/{id}")
    public ProductoDto detalle(@PathVariable UUID id) {
        return productoService.detalle(id);
    }
}
