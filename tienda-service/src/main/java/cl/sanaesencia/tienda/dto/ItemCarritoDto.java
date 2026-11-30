package cl.sanaesencia.tienda.dto;

import cl.sanaesencia.tienda.dominio.CarritoItem;
import java.util.UUID;

/**
 * Un producto dentro del carrito, con su subtotal.
 */
public record ItemCarritoDto(
        UUID id,
        UUID productoId,
        String nombre,
        Long precioUnitario,
        int cantidad,
        Long subtotal) {

    public static ItemCarritoDto desde(CarritoItem item) {
        return new ItemCarritoDto(
                item.getId(),
                item.getProducto().getId(),
                item.getProducto().getNombre(),
                item.getPrecioUnitario(),
                item.getCantidad(),
                item.getPrecioUnitario() * item.getCantidad());
    }
}
