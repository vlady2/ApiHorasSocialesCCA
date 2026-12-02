package sv.CCA.Asistencia_API.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "auditoria_asistencias")
public class Auditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "asistencia_id", nullable = false)
    private Asistencia asistencia;

    @Column(name = "estado_anterior", length = 20)
    private String estadoAnterior;

    @Column(name = "estado_nuevo", nullable = false, length = 20)
    private String estadoNuevo;

    @Column(name = "observacion_anterior", length = 500)
    private String observacionAnterior;

    @Column(name = "observacion_nueva", length = 500)
    private String observacionNueva;

    @Column(name = "motivo_cambio", length = 500)
    private String motivoCambio;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "cambiado_por_usuario_id", nullable = false)
    private Usuario usuario;

    @Column(name = "cambiado_en", insertable = false, updatable = false)
    private LocalDateTime cambiadoEn;

    public Auditoria() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Asistencia getAsistencia() { return asistencia; }
    public void setAsistencia(Asistencia asistencia) { this.asistencia = asistencia; }

    public String getEstadoAnterior() { return estadoAnterior; }
    public void setEstadoAnterior(String estadoAnterior) { this.estadoAnterior = estadoAnterior; }
    public String getEstadoNuevo() { return estadoNuevo; }
    public void setEstadoNuevo(String estadoNuevo) { this.estadoNuevo = estadoNuevo; }
    public String getObservacionAnterior() { return observacionAnterior; }
    public void setObservacionAnterior(String observacionAnterior) { this.observacionAnterior = observacionAnterior; }
    public String getObservacionNueva() { return observacionNueva; }
    public void setObservacionNueva(String observacionNueva) { this.observacionNueva = observacionNueva; }
    public String getMotivoCambio() { return motivoCambio; }
    public void setMotivoCambio(String motivoCambio) { this.motivoCambio = motivoCambio; }

    public Usuario getCambiadoPor() { return usuario; }
    public void setCambiadoPor(Usuario usuario) { this.usuario = usuario; }
    
    public LocalDateTime getCambiadoEn() { return cambiadoEn; }
}