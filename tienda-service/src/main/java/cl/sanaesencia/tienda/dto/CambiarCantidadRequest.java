package cl.sanaesencia.tienda.dto;

import jakarta.validation.constraints.Min;

/**
 * Petición para cambiar la cantidad de un item del carrito.
 */
public record CambiarCantidadRequest(@Min(1) int cantidad) {
}
