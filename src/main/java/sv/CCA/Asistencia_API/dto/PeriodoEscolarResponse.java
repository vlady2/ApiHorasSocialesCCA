
package sv.CCA.Asistencia_API.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record PeriodoEscolarResponse(
    Long id,
    String nombre,
    LocalDate fechaInicio,
    LocalDate fechaFin,
    boolean activo,
    LocalDateTime creadoEn
) {}