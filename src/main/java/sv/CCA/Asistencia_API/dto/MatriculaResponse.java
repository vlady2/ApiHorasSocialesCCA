package sv.CCA.Asistencia_API.dto;

import java.time.LocalDateTime;

public record MatriculaResponse(
    Long id,
    Long estudianteId,
    String estudiante,
    Long seccionId,
    String seccion,
    Long periodoId,
    LocalDateTime fechaMatricula,
    String estado
) {
}