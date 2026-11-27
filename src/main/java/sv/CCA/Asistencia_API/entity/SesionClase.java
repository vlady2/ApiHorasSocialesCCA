package sv.CCA.Asistencia_API.entity;

import java.time.LocalDateTime;
import java.time.LocalTime;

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
@Table(name = "sesiones_clase")
public class SesionClase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "horario_id", nullable = false)
    private HorarioClase horarioid;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha;

    @Column(name = "hora_inicio", nullable = false)
    private LocalTime horaI;

    @Column(name = "hora_fin", nullable = false)
    private LocalTime horaF;

    @Column(name = "estado", nullable = false)
    private String estado;

    @Column(name = "creada_en", nullable = false)
    private LocalDateTime creadoEn;

    public SesionClase() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public HorarioClase getHorarioClase() { return horarioid; }
    public void setHorarioClase(HorarioClase hClase) { this.horarioid = hClase; }
    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }
    public LocalTime getHoraInicio() { return horaI; }
    public void setHoraInicio(LocalTime horaInicio) { this.horaI = horaInicio; }
    public LocalTime getHoraFin() { return horaF; }
    public void setHoraFin(LocalTime horaFin) { this.horaF = horaFin; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public LocalDateTime getCreadoEn() { return creadoEn; }
}