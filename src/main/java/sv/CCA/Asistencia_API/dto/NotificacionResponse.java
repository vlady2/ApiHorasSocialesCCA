package sv.CCA.Asistencia_API.dto;

import java.time.LocalDateTime;
import java.util.List;

public class NotificacionResponse {

    private Long id;
    private String evento;
    private String mensaje;
    private Long estudianteId;
    private Long responsableId;
    private Long asistenciaId;
    private Long incidenciaId;
    private Long sesionId;
    private LocalDateTime creadaEn;
    private List<NotificacionEnvioResponse> envios;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEvento() {
        return evento;
    }

    public void setEvento(String evento) {
        this.evento = evento;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public Long getEstudianteId() {
        return estudianteId;
    }

    public void setEstudianteId(Long estudianteId) {
        this.estudianteId = estudianteId;
    }

    public Long getResponsableId() {
        return responsableId;
    }

    public void setResponsableId(Long responsableId) {
        this.responsableId = responsableId;
    }

    public Long getAsistenciaId() {
        return asistenciaId;
    }

    public void setAsistenciaId(Long asistenciaId) {
        this.asistenciaId = asistenciaId;
    }

    public Long getIncidenciaId() {
        return incidenciaId;
    }

    public void setIncidenciaId(Long incidenciaId) {
        this.incidenciaId = incidenciaId;
    }

    public Long getSesionId() {
        return sesionId;
    }

    public void setSesionId(Long sesionId) {
        this.sesionId = sesionId;
    }

    public LocalDateTime getCreadaEn() {
        return creadaEn;
    }

    public void setCreadaEn(LocalDateTime creadaEn) {
        this.creadaEn = creadaEn;
    }

    public List<NotificacionEnvioResponse> getEnvios() {
        return envios;
    }

    public void setEnvios(List<NotificacionEnvioResponse> envios) {
        this.envios = envios;
    }
}