package sv.CCA.Asistencia_API.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class MatriculaEstadoRequest {

    @NotBlank(message = "El estado es obligatorio")
    @Pattern(
        regexp = "ACTIVA|RETIRADA|FINALIZADA",
        message = "El estado debe ser ACTIVA, RETIRADA o FINALIZADA"
    )
    private String estado;

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}