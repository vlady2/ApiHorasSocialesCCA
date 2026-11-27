package sv.CCA.Asistencia_API.dto;

import java.time.LocalDateTime;

public record EnvNotificacionResponse(
    Long id,
    Long notificacionId,
    String canal,
    String destino,
    String estado,
    String proveedorReferencia,
    String respuestaProveedor,
    int intentos,
    LocalDateTime enviadoEn,
    LocalDateTime creadoEn
) {
}