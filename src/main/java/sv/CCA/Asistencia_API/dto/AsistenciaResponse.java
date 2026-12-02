package sv.CCA.Asistencia_API.dto;

import java.time.LocalDateTime;

public record AsistenciaResponse(

    Long id,

    Long sesionId,

    Long estudianteId,

    String estudiante,

    String estado,

    String observacion,

    Long usuarioId,

    String usuario,

    LocalDateTime registradoEn,

    LocalDateTime actualizadoEn

) {
}