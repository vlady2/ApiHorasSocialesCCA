package sv.CCA.Asistencia_API.dto;

import java.time.LocalDateTime;

public class ResponsableResponse {

    private Long id;
    private String nombres;
    private String apellidos;
    private String parentesco;
    private String telefono;
    private String correo;
    private Boolean activo;
    private LocalDateTime creadoEn;

    public ResponsableResponse(Long id, String nombres, String apellidos,
            String parentesco, String telefono, String correo,
            Boolean activo, LocalDateTime creadoEn) {

        this.id = id;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.parentesco = parentesco;
        this.telefono = telefono;
        this.correo = correo;
        this.activo = activo;
        this.creadoEn = creadoEn;
    }

    public Long getId() {
        return id;
    }

    public String getNombres() {
        return nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public String getParentesco() {
        return parentesco;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public Boolean getActivo() {
        return activo;
    }

    public LocalDateTime getCreadoEn() {
        return creadoEn;
    }
}