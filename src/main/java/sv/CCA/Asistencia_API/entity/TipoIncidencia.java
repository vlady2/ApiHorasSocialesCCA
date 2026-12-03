package sv.CCA.Asistencia_API.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "tipos_incidencias")
public class TipoIncidencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nivel_gravedad", nullable = false, unique = true)
    private String nivelGravedad;

    @Column(name = "requiere_contacto_urgente", nullable = false)
    private Boolean requiereContactoUrgente = false;

    public TipoIncidencia() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNivelGravedad() {
        return nivelGravedad;
    }

    public void setNivelGravedad(String nivelGravedad) {
        this.nivelGravedad = nivelGravedad;
    }

    public Boolean getRequiereContactoUrgente() {
        return requiereContactoUrgente;
    }

    public void setRequiereContactoUrgente(Boolean requiereContactoUrgente) {
        this.requiereContactoUrgente = requiereContactoUrgente;
    }
}