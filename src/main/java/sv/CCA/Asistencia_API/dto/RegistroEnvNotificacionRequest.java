package sv.CCA.Asistencia_API.dto;

import java.time.LocalDateTime;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RegistroEnvNotificacionRequest(
    @NotBlank(message = "CORREO,SMS")
    String canal,

    String destino,

    @NotBlank(message = "PENDIENTE,ENVIADO,FALLIDO")
    String estado,

    String proveedorReferencia,

    String respuestaProveedor,

    int intentos,

    LocalDateTime enviadoEn,

    @NotNull(message = "Debe seleccionar una notificacion")
    Long notificacionId
) {
}