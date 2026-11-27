package sv.CCA.Asistencia_API.dto;

import java.time.LocalDateTime;

public record AsignacionSecResponse(
    Long id,
    Long usuarioId,
    String usuario,
    Long seccionId,
    String seccion,
    Long periodoId,
    LocalDateTime fechaAsginacion,
    boolean activo
) {
}