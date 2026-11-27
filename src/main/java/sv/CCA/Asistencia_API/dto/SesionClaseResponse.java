package sv.CCA.Asistencia_API.dto;

import java.time.LocalDateTime;
import java.time.LocalTime;

public record SesionClaseResponse(
    Long id,
    Long horarioid,
    LocalDateTime fecha,
    LocalTime horaI,
    LocalTime horaF,
    String estado,
    LocalDateTime creadaEn
) {
}