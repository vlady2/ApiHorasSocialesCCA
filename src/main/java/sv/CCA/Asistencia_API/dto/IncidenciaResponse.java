package sv.CCA.Asistencia_API.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record IncidenciaResponse(

    Long id,
    Long estudianteId,
    String nombreEstudiante,
    Long tipoIncidenciaId,
    String nivelGravedad,
    Boolean requiereContactoUrgente,
    Long sesionId,
    LocalDate fechaSesion,
    Long registradoPorId,
    String nombreRegistradoPor,
    String descripcion,
    LocalDateTime fechaIncidencia,
    String estado

) {
}