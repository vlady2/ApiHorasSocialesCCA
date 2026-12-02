package sv.CCA.Asistencia_API.dto;

import java.time.LocalDateTime;

public record JustificacionResponse(

    Long id,
    Long asistenciaId,
    Long estudianteId,
    String nombreEstudiante,
    String descripcion,
    String documentoUrl,
    String estado,
    Long registradoPorId,
    String nombreRegistradoPor,
    Long revisadoPorId,
    String nombreRevisadoPor,
    LocalDateTime fechaSolicitud,
    LocalDateTime fechaRevision,
    String observacionRevision

) {
}