package cl.sanaesencia.tienda.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Carrito de compras de un paciente. Se crea al primer item (un carrito por paciente).
 * paciente_id es un UUID plano sin FK: el paciente vive en otro servicio.
 */
@Entity
@Table(name = "carrito")
public class Carrito {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "paciente_id", nullable = false, unique = true)
    private UUID pacienteId;

    @Column(name = "creado_en", nullable = false, columnDefinition = "timestamptz")
    private LocalDateTime creadoEn;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getPacienteId() {
        return pacienteId;
    }

    public void setPacienteId(UUID pacienteId) {
        this.pacienteId = pacienteId;
    }

    public LocalDateTime getCreadoEn() {
        return creadoEn;
    }

    public void setCreadoEn(LocalDateTime creadoEn) {
        this.creadoEn = creadoEn;
    }
}
