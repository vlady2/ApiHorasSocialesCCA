package sv.CCA.Asistencia_API.entity;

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
@Table(name = "horarios_clase")
public class HorarioClase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "seccion_id", nullable = false)
    private Seccion seccion;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "periodo_id", nullable = false)
    private PeriodoEscolar periodo;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "oferta_id", nullable = false)
    private OfertaAsg ofertaAsg;

    @Column(name = "tipo_sesion", nullable = false)
    private String tipoSesion;

    @Column(name = "dia_semana", nullable = false)
    private String diaSemana;

    @Column(name = "hora_inicio", nullable = false)
    private LocalTime horaI;

    @Column(name = "hora_fin", nullable = false)
    private LocalTime horaF;

    @Column(name = "activo", nullable = false)
    private boolean activo;

    public HorarioClase() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Seccion getSeccion() { return seccion; }
    public void setSeccion(Seccion seccion) { this.seccion = seccion; }
    public PeriodoEscolar getPeriodoEscolar() { return periodo; }
    public void setPeriodoEscolar(PeriodoEscolar periodoEscolar) { this.periodo = periodoEscolar; }
    public OfertaAsg getOfertaAsg() { return ofertaAsg; }
    public void setOfertaAsg(OfertaAsg ofertaAsg) { this.ofertaAsg = ofertaAsg; }
    public String getTipoSesion() { return tipoSesion; }
    public void setTipoSesion(String tSesion) { this.tipoSesion = tSesion; }
    public String getDiaSemana() { return diaSemana; }
    public void setDiaSemana(String dSemana) { this.diaSemana = dSemana; }
    public LocalTime getHoraInicio() { return horaI; }
    public void setHoraInicio(LocalTime horaInicio) { this.horaI = horaInicio; }
    public LocalTime getHoraFin() { return horaF; }
    public void setHoraFin(LocalTime horaFin) { this.horaF = horaFin; }
    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }
}