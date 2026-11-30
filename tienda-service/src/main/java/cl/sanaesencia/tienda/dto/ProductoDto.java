package cl.sanaesencia.tienda.dto;

import cl.sanaesencia.tienda.dominio.Producto;
import java.util.UUID;

/**
 * Vista pública de un producto a la venta.
 */
public record ProductoDto(
        UUID id,
        String nombre,
        String descripcion,
        Long precio,
        String categoriaEspecialidad,
        int stock,
        String imagenUrl) {

    public static ProductoDto desde(Producto producto) {
        return new ProductoDto(
                producto.getId(),
                producto.getNombre(),
                producto.getDescripcion(),
                producto.getPrecio(),
                producto.getCategoriaEspecialidad(),
                producto.getStock(),
                producto.getImagenUrl());
    }
}
