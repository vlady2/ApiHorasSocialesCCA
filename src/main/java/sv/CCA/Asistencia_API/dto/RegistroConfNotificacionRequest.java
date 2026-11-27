package sv.CCA.Asistencia_API.dto;

import jakarta.validation.constraints.NotBlank;

public record RegistroConfNotificacionRequest(
    @NotBlank(message = "Eventos: AUSENCIA,INCIDENCIA,INCIDENCIA_MUY_GRAVE,SESION_PENDIENTE")
    String evento,

    @NotBlank(message = "Canales: CORREO,SMS")
    String canal,

    Boolean habilitada
) {
}