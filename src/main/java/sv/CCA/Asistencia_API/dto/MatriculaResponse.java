package sv.CCA.Asistencia_API.dto;

import java.time.LocalDate;

public class MatriculaResponse {

    private Long id;

    private Long estudianteId;
    private String estudianteNie;
    private String estudianteNombres;
    private String estudianteApellidos;

    private Long seccionId;
    private String seccionNombre;
    private String seccionGrado;
    private String nivelEducativo;

    private Long periodoId;
    private String periodoNombre;

    private LocalDate fechaMatricula;
    private String estado;

    public MatriculaResponse(Long id,
            Long estudianteId, String estudianteNie,
            String estudianteNombres, String estudianteApellidos,
            Long seccionId, String seccionNombre,
            String seccionGrado, String nivelEducativo,
            Long periodoId, String periodoNombre,
            LocalDate fechaMatricula, String estado) {

        this.id = id;
        this.estudianteId = estudianteId;
        this.estudianteNie = estudianteNie;
        this.estudianteNombres = estudianteNombres;
        this.estudianteApellidos = estudianteApellidos;
        this.seccionId = seccionId;
        this.seccionNombre = seccionNombre;
        this.seccionGrado = seccionGrado;
        this.nivelEducativo = nivelEducativo;
        this.periodoId = periodoId;
        this.periodoNombre = periodoNombre;
        this.fechaMatricula = fechaMatricula;
        this.estado = estado;
    }

    public Long getId() {
        return id;
    }

    public Long getEstudianteId() {
        return estudianteId;
    }

    public String getEstudianteNie() {
        return estudianteNie;
    }

    public String getEstudianteNombres() {
        return estudianteNombres;
    }

    public String getEstudianteApellidos() {
        return estudianteApellidos;
    }

    public Long getSeccionId() {
        return seccionId;
    }

    public String getSeccionNombre() {
        return seccionNombre;
    }

    public String getSeccionGrado() {
        return seccionGrado;
    }

    public String getNivelEducativo() {
        return nivelEducativo;
    }

    public Long getPeriodoId() {
        return periodoId;
    }

    public String getPeriodoNombre() {
        return periodoNombre;
    }

    public LocalDate getFechaMatricula() {
        return fechaMatricula;
    }

    public String getEstado() {
        return estado;
    }
}