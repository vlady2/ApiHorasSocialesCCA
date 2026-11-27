package sv.CCA.Asistencia_API.dto;

import java.time.LocalDateTime;

public record JustificacionResponse(
    Long id,
    Long asistenciaId,
    String asistencia,
    Long estudianteId,
    String estudiante,
    String descripcion,
    String url,
    String estado,
    Long usuarioId,
    String usuario,
    LocalDateTime fsolicitud,
    LocalDateTime fRevicion,
    String observacion
) {
}