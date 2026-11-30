package cl.sanaesencia.clinica.dominio;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * Profesional de la salud que atiende en la clínica.
 * diasAtencion usa el estándar ISO: 1=lunes ... 7=domingo.
 */
@Entity
@Table(name = "especialista")
public class Especialista {

    @Id
    private UUID id;

    @Column(name = "primer_nombre", nullable = false)
    private String primerNombre;

    @Column(name = "segundo_nombre")
    private String segundoNombre;

    @Column(name = "apellido_paterno", nullable = false)
    private String apellidoPaterno;

    @Column(name = "apellido_materno", nullable = false)
    private String apellidoMaterno;

    @Column(nullable = false)
    private String descripcion;

    private String email;

    private String telefono;

    @Column(name = "imagen_url")
    private String imagenUrl;

    @Column(nullable = false)
    private boolean activo;

    @ManyToMany
    @JoinTable(
            name = "especialista_especialidad",
            joinColumns = @JoinColumn(name = "especialista_id"),
            inverseJoinColumns = @JoinColumn(name = "especialidad_id")
    )
    private Set<Especialidad> especialidades = new HashSet<>();

    @ElementCollection
    @CollectionTable(name = "especialista_dia", joinColumns = @JoinColumn(name = "especialista_id"))
    @Column(name = "dia_semana")
    @JdbcTypeCode(SqlTypes.SMALLINT)
    private Set<Integer> diasAtencion = new HashSet<>();

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getPrimerNombre() {
        return primerNombre;
    }

    public void setPrimerNombre(String primerNombre) {
        this.primerNombre = primerNombre;
    }

    public String getSegundoNombre() {
        return segundoNombre;
    }

    public void setSegundoNombre(String segundoNombre) {
        this.segundoNombre = segundoNombre;
    }

    public String getApellidoPaterno() {
        return apellidoPaterno;
    }

    public void setApellidoPaterno(String apellidoPaterno) {
        this.apellidoPaterno = apellidoPaterno;
    }

    public String getApellidoMaterno() {
        return apellidoMaterno;
    }

    public void setApellidoMaterno(String apellidoMaterno) {
        this.apellidoMaterno = apellidoMaterno;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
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

    public Set<Especialidad> getEspecialidades() {
        return especialidades;
    }

    public void setEspecialidades(Set<Especialidad> especialidades) {
        this.especialidades = especialidades;
    }

    public Set<Integer> getDiasAtencion() {
        return diasAtencion;
    }

    public void setDiasAtencion(Set<Integer> diasAtencion) {
        this.diasAtencion = diasAtencion;
    }

    /** Nombre completo armado con las partes no vacías. */
    public String getNombreCompleto() {
        StringBuilder sb = new StringBuilder();
        agregar(sb, primerNombre);
        agregar(sb, segundoNombre);
        agregar(sb, apellidoPaterno);
        agregar(sb, apellidoMaterno);
        return sb.toString();
    }

    private void agregar(StringBuilder sb, String parte) {
        if (parte != null && !parte.isBlank()) {
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(parte);
        }
    }
}
