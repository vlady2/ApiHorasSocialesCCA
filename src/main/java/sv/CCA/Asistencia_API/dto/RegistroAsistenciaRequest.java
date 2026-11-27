package sv.CCA.Asistencia_API.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RegistroAsistenciaRequest(

    @NotBlank(message = "Estados disponibles PRESENTE,AUSENTE,TARDANZA,JUSTIFICADA")
    String estado,

    String observacion,

    @NotNull(message = "Debe seleccionar una sesion")
    Long sesionId,

    @NotNull(message = "Debe seleccionar un estudiante")
    Long estudianteId,

    @NotNull(message = "Debe seleccionar un usuario")
    Long usuarioId
) {
}