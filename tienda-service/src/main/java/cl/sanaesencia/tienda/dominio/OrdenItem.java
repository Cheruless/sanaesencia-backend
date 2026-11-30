package cl.sanaesencia.tienda.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import java.util.UUID;

/**
 * Item de una orden. Lleva el nombre del producto denormalizado
 * para que el historial no cambie si el producto se renombra después.
 */
@Entity
@Table(name = "orden_item")
public class OrdenItem {

    @EmbeddedId
    private OrdenItemId id = new OrdenItemId();

    @MapsId("ordenId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "orden_id")
    private Orden orden;

    @Column(name = "producto_nombre", nullable = false)
    private String productoNombre;

    @Column(nullable = false)
    private int cantidad;

    @Column(name = "precio_unitario", nullable = false, columnDefinition = "numeric(10,0)")
    private Long precioUnitario;

    public OrdenItemId getId() {
        return id;
    }

    public void setId(OrdenItemId id) {
        this.id = id;
    }

    public Orden getOrden() {
        return orden;
    }

    public void setOrden(Orden orden) {
        this.orden = orden;
    }

    public UUID getProductoId() {
        return id.getProductoId();
    }

    public void setProductoId(UUID productoId) {
        this.id.setProductoId(productoId);
    }

    public String getProductoNombre() {
        return productoNombre;
    }

    public void setProductoNombre(String productoNombre) {
        this.productoNombre = productoNombre;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public Long getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(Long precioUnitario) {
        this.precioUnitario = precioUnitario;
    }
}
