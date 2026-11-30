package cl.sanaesencia.tienda.dto;

import jakarta.validation.constraints.Min;
import java.util.UUID;

/**
 * Petición para agregar un producto al carrito.
 */
public record AgregarItemRequest(UUID productoId, @Min(1) int cantidad) {
}
