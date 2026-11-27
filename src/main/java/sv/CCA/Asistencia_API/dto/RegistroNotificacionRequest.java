package sv.CCA.Asistencia_API.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RegistroNotificacionRequest(
    @NotBlank(message = "AUSENCIA,INCIDENCIA,INCIDENCIA_MUY_GRAVE,SESION_PENDIENTE")
    String evento,

    String mensaje,

    @NotNull(message = "Debe seleccionar un estudiante")
    Long estudianteId,

    @NotNull(message = "Debe seleccionar un responsable")
    Long responsableId,
    
    @NotNull(message = "Debe seleccionar una asistencia")
    Long asistenciaId,

    @NotNull(message = "Debe seleccionar una incidencia")
    Long incidenciaId,

    @NotNull(message = "Debe seleccionar una sesion")
    Long sesioId
) {
}