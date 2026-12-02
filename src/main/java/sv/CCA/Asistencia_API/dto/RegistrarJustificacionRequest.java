package sv.CCA.Asistencia_API.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegistrarJustificacionRequest(

    @NotNull(message = "La asistencia es obligatoria")
    Long asistenciaId,

    @NotNull(message = "El estudiante es obligatorio")
    Long solicitadoPorEstudianteId,

    @NotBlank(message = "La descripción es obligatoria")
    @Size(max = 500, message = "La descripción no puede superar 500 caracteres")
    String descripcion,

    @Size(max = 500, message = "La URL del documento no puede superar 500 caracteres")
    String documentoUrl

) {
}