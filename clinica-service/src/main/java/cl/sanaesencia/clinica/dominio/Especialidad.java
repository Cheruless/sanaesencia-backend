package cl.sanaesencia.clinica.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * Especialidad médica ofrecida por la clínica.
 * El precio base está en pesos chilenos enteros.
 */
@Entity
@Table(name = "especialidad")
public class Especialidad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String codigo;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String descripcion;

    // columnDefinition y @JdbcTypeCode hacen coincidir el mapeo Java con los
    // tipos de la BD (numeric y smallint) para la validación de esquema.
    @Column(name = "precio_base", nullable = false, columnDefinition = "numeric(10,0)")
    private Long precioBase;

    @Column(name = "bloques_por_sesion", nullable = false)
    @JdbcTypeCode(SqlTypes.SMALLINT)
    private int bloquesPorSesion;

    @Column(name = "duracion_bloque_min", nullable = false)
    @JdbcTypeCode(SqlTypes.SMALLINT)
    private int duracionBloqueMin;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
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

    public Long getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(Long precioBase) {
        this.precioBase = precioBase;
    }

    public int getBloquesPorSesion() {
        return bloquesPorSesion;
    }

    public void setBloquesPorSesion(int bloquesPorSesion) {
        this.bloquesPorSesion = bloquesPorSesion;
    }

    public int getDuracionBloqueMin() {
        return duracionBloqueMin;
    }

    public void setDuracionBloqueMin(int duracionBloqueMin) {
        this.duracionBloqueMin = duracionBloqueMin;
    }
}
