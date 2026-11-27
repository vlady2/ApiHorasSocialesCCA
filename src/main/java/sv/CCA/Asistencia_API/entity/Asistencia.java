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
@Table(name = "asistencias")
public class Asistencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "sesion_id", nullable = false)
    private SesionClase sesion;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "estudiante_id", nullable = false)
    private Estudiante estudianteId;

    @Column(name = "estado", nullable = false)
    private String estado;

    @Column(name = "observacion", nullable = false, length = 500)
    private String observacion;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "registrado_por_usuario_id", nullable = false)
    private Usuario usuarioId;

    @Column(name = "registrado_en", nullable = false)
    private LocalDateTime registradoEn;

    @Column(name = "actualizado_en", nullable = false)
    private LocalDateTime actualizadoEn;

    public Asistencia() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public SesionClase getSesion() { return sesion; }
    public void setSesion(SesionClase sesion) { this.sesion = sesion; }
    public Estudiante getEstudiante() { return estudianteId; }
    public void setEstudiante(Estudiante estudiante) { this.estudianteId = estudiante; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }
    public Usuario getUsuarioRegistra() { return usuarioId; }
    public void setUsuarioRegistra(Usuario usuario) { this.usuarioId = usuario; }
    public LocalDateTime getRegistradoEn() { return registradoEn; }
    public LocalDateTime getActualizadoEn() { return actualizadoEn; }
}