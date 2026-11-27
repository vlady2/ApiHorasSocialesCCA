package sv.CCA.Asistencia_API.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "tipos_incidencias")
public class TipoIncidencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;

    @JoinColumn(name = "nivel_gravedad", nullable = false, unique = true)
    private String nivelGravedad;

    @Column(name = "requiere_contacto_urgente", nullable = false)
    private Boolean requiereContacto = true;

    public TipoIncidencia() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNivelGravedad() { return nivelGravedad; }
    public void setNivelGravedad(String nivelGravedad) { this.nivelGravedad = nivelGravedad; }
    public Boolean getRequiereContactoUrgente() { return requiereContacto; }
    public void setRequiereContactoUrgente(Boolean requiereContacto) { this.requiereContacto = requiereContacto; }
}