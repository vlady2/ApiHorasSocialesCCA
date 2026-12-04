package sv.CCA.Asistencia_API.dto;

import java.util.List;

public class ReporteAsistenciaResponse {

    private Long totalRegistros;
    private Long presentes;
    private Long ausentes;
    private Long tardanzas;
    private Long justificadas;
    private Double porcentajeAsistencia;

    private List<DetalleAsistenciaReporteResponse> registros;

    public Long getTotalRegistros() {
        return totalRegistros;
    }

    public void setTotalRegistros(Long totalRegistros) {
        this.totalRegistros = totalRegistros;
    }

    public Long getPresentes() {
        return presentes;
    }

    public void setPresentes(Long presentes) {
        this.presentes = presentes;
    }

    public Long getAusentes() {
        return ausentes;
    }

    public void setAusentes(Long ausentes) {
        this.ausentes = ausentes;
    }

    public Long getTardanzas() {
        return tardanzas;
    }

    public void setTardanzas(Long tardanzas) {
        this.tardanzas = tardanzas;
    }

    public Long getJustificadas() {
        return justificadas;
    }

    public void setJustificadas(Long justificadas) {
        this.justificadas = justificadas;
    }

    public Double getPorcentajeAsistencia() {
        return porcentajeAsistencia;
    }

    public void setPorcentajeAsistencia(Double porcentajeAsistencia) {
        this.porcentajeAsistencia = porcentajeAsistencia;
    }

    public List<DetalleAsistenciaReporteResponse> getRegistros() {
        return registros;
    }

    public void setRegistros(
            List<DetalleAsistenciaReporteResponse> registros) {
        this.registros = registros;
    }
}