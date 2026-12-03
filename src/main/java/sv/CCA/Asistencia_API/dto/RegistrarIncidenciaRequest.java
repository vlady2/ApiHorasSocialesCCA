package sv.CCA.Asistencia_API.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegistrarIncidenciaRequest(

    @NotNull(message = "El estudiante es obligatorio")
    Long estudianteId,

    @NotNull(message = "El tipo de incidencia es obligatorio")
    Long tipoIncidenciaId,

    Long sesionId,

    @NotBlank(message = "La descripción es obligatoria")
    @Size(max = 1000, message = "La descripción no puede superar 1000 caracteres")
    String descripcion

) {
}