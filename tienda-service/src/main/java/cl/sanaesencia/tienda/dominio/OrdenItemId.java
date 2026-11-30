package cl.sanaesencia.tienda.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/**
 * Clave compuesta de OrdenItem: orden_id + producto_id.
 */
@Embeddable
public class OrdenItemId implements Serializable {

    @Column(name = "orden_id", nullable = false)
    private UUID ordenId;

    @Column(name = "producto_id", nullable = false)
    private UUID productoId;

    public OrdenItemId() {
    }

    public OrdenItemId(UUID ordenId, UUID productoId) {
        this.ordenId = ordenId;
        this.productoId = productoId;
    }

    public UUID getOrdenId() {
        return ordenId;
    }

    public void setOrdenId(UUID ordenId) {
        this.ordenId = ordenId;
    }

    public UUID getProductoId() {
        return productoId;
    }

    public void setProductoId(UUID productoId) {
        this.productoId = productoId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof OrdenItemId otro)) {
            return false;
        }
        return Objects.equals(ordenId, otro.ordenId) && Objects.equals(productoId, otro.productoId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ordenId, productoId);
    }
}
