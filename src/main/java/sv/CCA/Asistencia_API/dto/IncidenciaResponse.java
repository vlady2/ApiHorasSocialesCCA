package sv.CCA.Asistencia_API.dto;

import java.time.LocalDateTime;

public record IncidenciaResponse(
    Long id,
    Long estudianteId,
    String estudiante,
    Long tipoIncidenciaId,
    String tipoIncidencia,
    Long sessionId,
    Long usuarioId,
    String usuario,
    String descripcion,
    LocalDateTime fechaIncidencia,
    String estado
) {
}