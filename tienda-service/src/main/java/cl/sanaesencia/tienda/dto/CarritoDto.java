package cl.sanaesencia.tienda.dto;

import java.util.List;

/**
 * Contenido completo del carrito de un paciente.
 */
public record CarritoDto(List<ItemCarritoDto> items, Long total) {
}
