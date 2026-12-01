
package sv.CCA.Asistencia_API.entity;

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
@Table(name = "ofertas_asignatura")
public class OfertaAsg {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "asignatura_id", nullable = false)
    private Asignatura asignatura;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "seccion_id", nullable = false)
    private Seccion seccion;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "periodo_id", nullable = false)
    private PeriodoEscolar periodo;

    @Column(name = "activa", nullable = false)
    private Boolean activa = true;

    public OfertaAsg() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Asignatura getAsignatura() { return asignatura; }
    public void setAsignatura(Asignatura asignatura) {
        this.asignatura = asignatura;
    }

    public Seccion getSeccion() { return seccion; }
    public void setSeccion(Seccion seccion) {
        this.seccion = seccion;
    }

    public PeriodoEscolar getPeriodo() { return periodo; }
    public void setPeriodo(PeriodoEscolar periodo) {
        this.periodo = periodo;
    }

    public Boolean getActiva() { return activa; }
    public void setActiva(Boolean activa) {
        this.activa = activa;
    }
}