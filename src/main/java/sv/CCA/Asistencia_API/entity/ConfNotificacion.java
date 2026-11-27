package sv.CCA.Asistencia_API.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "configuracion_notificaciones")
public class ConfNotificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;

    @Column(name = "evento", nullable = false)
    private String evento;

    @Column(name = "canal", nullable = false)
    private String canal;

    @Column(name = "habilitada", nullable = false)
    private Boolean habilitada = true;

    public ConfNotificacion() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getEvento() { return evento; }
    public void setEvento(String evento) { this.evento = evento; }
    public String getCanal() { return canal; }
    public void setCanal(String canal) { this.canal = canal; }
    public Boolean getHabilitada() { return habilitada; }
    public void setHabilitada(Boolean habilitada) { this.habilitada = habilitada; }
}