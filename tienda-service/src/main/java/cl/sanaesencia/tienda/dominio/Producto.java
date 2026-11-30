package cl.sanaesencia.tienda.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

/**
 * Producto natural a la venta. Los precios son pesos chilenos enteros.
 */
@Entity
@Table(name = "producto")
public class Producto {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String descripcion;

    // columnDefinition hace coincidir el tipo con numeric(10,0) en la validación de esquema.
    @Column(nullable = false, columnDefinition = "numeric(10,0)")
    private Long precio;

    @Column(name = "categoria_especialidad", nullable = false)
    private String categoriaEspecialidad;

    @Column(nullable = false)
    private int stock;

    @Column(name = "imagen_url")
    private String imagenUrl;

    @Column(nullable = false)
    private boolean activo;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Long getPrecio() {
        return precio;
    }

    public void setPrecio(Long precio) {
        this.precio = precio;
    }

    public String getCategoriaEspecialidad() {
        return categoriaEspecialidad;
    }

    public void setCategoriaEspecialidad(String categoriaEspecialidad) {
        this.categoriaEspecialidad = categoriaEspecialidad;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}
