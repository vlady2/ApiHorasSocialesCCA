package sv.CCA.Asistencia_API.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CambiarEstadoIncidenciaRequest(

    @NotBlank(message = "El estado es obligatorio")
    @Pattern(
        regexp = "EN_REVISION|ATENDIDA|CERRADA",
        message = "El estado debe ser EN_REVISION, ATENDIDA o CERRADA"
    )
    String estado

) {
}