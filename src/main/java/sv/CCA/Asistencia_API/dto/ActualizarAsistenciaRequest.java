package sv.CCA.Asistencia_API.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ActualizarAsistenciaRequest(

    @NotBlank(message = "El estado es obligatorio")
    @Pattern(
        regexp = "PRESENTE|AUSENTE|TARDANZA",
        message = "Los estados permitidos son PRESENTE, AUSENTE y TARDANZA"
    )
    String estado,

    @Size(max = 500, message = "La observación no puede superar 500 caracteres")
    String observacion,

    @NotBlank(message = "Debe indicar el motivo de la corrección")
    @Size(max = 500, message = "El motivo no puede superar 500 caracteres")
    String motivoCambio

) {
}