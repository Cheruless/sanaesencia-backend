package cl.sanaesencia.tienda.dto;

import cl.sanaesencia.tienda.dominio.EstadoOrden;
import cl.sanaesencia.tienda.dominio.Orden;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Orden de compra con sus items.
 */
public record OrdenDto(
        UUID id,
        EstadoOrden estado,
        Long total,
        String pasarela,
        String pasarelaRef,
        LocalDateTime creadoEn,
        LocalDateTime pagadaEn,
        List<OrdenItemDto> items) {

    public static OrdenDto desde(Orden orden) {
        List<OrdenItemDto> items = orden.getItems().stream()
                .map(OrdenItemDto::desde)
                .toList();
        return new OrdenDto(
                orden.getId(),
                orden.getEstado(),
                orden.getTotal(),
                orden.getPasarela(),
                orden.getPasarelaRef(),
                orden.getCreadoEn(),
                orden.getPagadaEn(),
                items);
    }
}
