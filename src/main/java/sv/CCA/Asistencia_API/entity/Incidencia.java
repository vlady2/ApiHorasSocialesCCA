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
@Table(name = "incidencias")
public class Incidencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "estudiante_id", nullable = false)
    private Estudiante estudiante;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "tipo_incidencia_id", nullable = false)
    private TipoIncidencia tipoIncidencia;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "sesion_id", nullable = false)
    private SesionClase sesion;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "registrado_por_usuario_id", nullable = false)
    private Usuario usuario;

    @Column(name = "descripcion", nullable = false)
    private String descripcion;

    @Column(name = "fecha_incidencia", nullable = false)
    private LocalDateTime fechaIncidencia;

    @Column(name = "estado", nullable = false)
    private String estado;

    public Incidencia() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Estudiante getEstudiante() { return estudiante; }
    public void setEstudiante(Estudiante estudiante) { this.estudiante = estudiante; }
    public TipoIncidencia getTipIncidencia() { return tipoIncidencia; }
    public void setTipIncidencia(TipoIncidencia tIncidencia) { this.tipoIncidencia = tIncidencia; }
    public SesionClase getSesionClase() { return sesion; }
    public void setSesion(SesionClase sClase) { this.sesion = sClase; }
    public Usuario getUsuarioRegistra() { return usuario; }
    public void setUsuarioRegistra(Usuario usuario) { this.usuario = usuario; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descipcion) { this.descripcion = descipcion; }
    public LocalDateTime getFechaIncidencia() { return fechaIncidencia; }
    public void setFechaIncidencia(LocalDateTime fechaIncidencia) { this.fechaIncidencia = fechaIncidencia; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}