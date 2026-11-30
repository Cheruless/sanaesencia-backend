package cl.sanaesencia.tienda.dto;

import cl.sanaesencia.tienda.dominio.OrdenItem;
import java.util.UUID;

/**
 * Item de una orden, con los datos congelados al momento de comprar.
 */
public record OrdenItemDto(
        UUID productoId,
        String productoNombre,
        int cantidad,
        Long precioUnitario,
        Long subtotal) {

    public static OrdenItemDto desde(OrdenItem item) {
        return new OrdenItemDto(
                item.getProductoId(),
                item.getProductoNombre(),
                item.getCantidad(),
                item.getPrecioUnitario(),
                item.getPrecioUnitario() * item.getCantidad());
    }
}
