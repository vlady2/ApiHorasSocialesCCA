package sv.CCA.Asistencia_API.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class EstudianteResponse {

    private Long id;
    private Long responsableId;
    private String responsableNombres;
    private String responsableApellidos;
    private String nie;
    private String nombres;
    private String apellidos;
    private LocalDate fechaNacimiento;
    private String sexo;
    private Boolean activo;
    private LocalDateTime creadoEn;
    private LocalDateTime actualizadoEn;

    public EstudianteResponse(Long id, Long responsableId,
            String responsableNombres, String responsableApellidos,
            String nie, String nombres, String apellidos,
            LocalDate fechaNacimiento, String sexo, Boolean activo,
            LocalDateTime creadoEn, LocalDateTime actualizadoEn) {

        this.id = id;
        this.responsableId = responsableId;
        this.responsableNombres = responsableNombres;
        this.responsableApellidos = responsableApellidos;
        this.nie = nie;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.fechaNacimiento = fechaNacimiento;
        this.sexo = sexo;
        this.activo = activo;
        this.creadoEn = creadoEn;
        this.actualizadoEn = actualizadoEn;
    }

    public Long getId() {
        return id;
    }

    public Long getResponsableId() {
        return responsableId;
    }

    public String getResponsableNombres() {
        return responsableNombres;
    }

    public String getResponsableApellidos() {
        return responsableApellidos;
    }

    public String getNie() {
        return nie;
    }

    public String getNombres() {
        return nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public String getSexo() {
        return sexo;
    }

    public Boolean getActivo() {
        return activo;
    }

    public LocalDateTime getCreadoEn() {
        return creadoEn;
    }

    public LocalDateTime getActualizadoEn() {
        return actualizadoEn;
    }
}