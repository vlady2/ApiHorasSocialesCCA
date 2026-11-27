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
@Table(name = "justificaciones_asistencia")
public class Justificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "asistencia_id", nullable = false)
    private Asistencia asistencia;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "solicitado_por_estudiante_id", nullable = false)
    private Estudiante estudiante;

    @Column(name = "descripcion", nullable = false, length = 500)
    private String descripcion;

    @Column(name = "documento_url", nullable = false, length = 500)
    private String documentoUrl;

    @Column(name = "estado", nullable = false)
    private String estado;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "revisado_por_usuario_id", nullable = false)
    private Usuario usuario;

    @Column(name = "fecha_solicitud", nullable = false)
    private LocalDateTime fSolicitud;

    @Column(name = "fecha_revision")
    private LocalDateTime fRevicion;

    @Column(name = "observacion_revision", nullable = false, length = 500)
    private String observacionRevision;

    public Justificacion() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Asistencia getAsistencia() { return asistencia; }
    public void setAsistencia(Asistencia asistencia) { this.asistencia = asistencia; }
    public Estudiante getEstudianteSolicita() { return estudiante; }
    public void setEstudianteSolicita(Estudiante estudiante) { this.estudiante = estudiante; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getDocURL() { return documentoUrl; }
    public void setDocURL(String docURL) { this.documentoUrl = docURL; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public Usuario getUsuarioRevisa() { return usuario; }
    public void setUsuarioRevisa(Usuario usuario) { this.usuario = usuario; }
    public LocalDateTime getFechaSolicitud() { return fSolicitud; }
    public LocalDateTime getFechaRevicion() { return fRevicion; }
    public void setFechaRevicion(LocalDateTime fRevicion) { this.fRevicion = fRevicion; }
    public String getObservacion() { return observacionRevision; }
    public void setObservacion(String observacionRevision) { this.observacionRevision = observacionRevision; }
}