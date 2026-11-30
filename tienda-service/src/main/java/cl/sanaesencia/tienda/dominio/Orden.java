package cl.sanaesencia.tienda.dominio;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Orden de compra de un paciente. paciente_id es un UUID plano sin FK:
 * el paciente vive en otro servicio (ownership de microservicios).
 */
@Entity
@Table(name = "orden")
public class Orden {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "paciente_id", nullable = false)
    private UUID pacienteId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoOrden estado;

    @Column(nullable = false, columnDefinition = "numeric(10,0)")
    private Long total;

    private String pasarela;

    @Column(name = "pasarela_ref")
    private String pasarelaRef;

    @Column(name = "creado_en", nullable = false, columnDefinition = "timestamptz")
    private LocalDateTime creadoEn;

    @Column(name = "pagada_en", columnDefinition = "timestamptz")
    private LocalDateTime pagadaEn;

    @OneToMany(mappedBy = "orden", cascade = CascadeType.ALL)
    private List<OrdenItem> items = new ArrayList<>();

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

    public EstadoOrden getEstado() {
        return estado;
    }

    public void setEstado(EstadoOrden estado) {
        this.estado = estado;
    }

    public Long getTotal() {
        return total;
    }

    public void setTotal(Long total) {
        this.total = total;
    }

    public String getPasarela() {
        return pasarela;
    }

    public void setPasarela(String pasarela) {
        this.pasarela = pasarela;
    }

    public String getPasarelaRef() {
        return pasarelaRef;
    }

    public void setPasarelaRef(String pasarelaRef) {
        this.pasarelaRef = pasarelaRef;
    }

    public LocalDateTime getCreadoEn() {
        return creadoEn;
    }

    public void setCreadoEn(LocalDateTime creadoEn) {
        this.creadoEn = creadoEn;
    }

    public LocalDateTime getPagadaEn() {
        return pagadaEn;
    }

    public void setPagadaEn(LocalDateTime pagadaEn) {
        this.pagadaEn = pagadaEn;
    }

    public List<OrdenItem> getItems() {
        return items;
    }

    public void setItems(List<OrdenItem> items) {
        this.items = items;
    }
}
