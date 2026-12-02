package sv.CCA.Asistencia_API.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegistroAsistenciaRequest(

    @NotNull(message = "Debe seleccionar una sesión")
    Long sesionId,

    @NotNull(message = "Debe seleccionar un estudiante")
    Long estudianteId,

    @NotNull(message = "El estado es obligatorio")
    @Pattern(
        regexp = "PRESENTE|AUSENTE|TARDANZA",
        message = "Los estados permitidos son PRESENTE, AUSENTE y TARDANZA"
    )
    String estado,

    @Size(max = 500, message = "La observación no puede superar 500 caracteres")
    String observacion

) {
}