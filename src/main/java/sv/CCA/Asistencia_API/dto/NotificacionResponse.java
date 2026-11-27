package sv.CCA.Asistencia_API.dto;

import java.time.LocalDateTime;

public record NotificacionResponse(
    Long id,
    Long estudianteId,
    String estudiante,
    Long responsableId,
    String responsable,
    Long asistenciaId,
    Long incidenciaId,
    String incidencia,
    Long sesionId,
    String evento,
    String mensaje,
    LocalDateTime creadaEn
) {
}