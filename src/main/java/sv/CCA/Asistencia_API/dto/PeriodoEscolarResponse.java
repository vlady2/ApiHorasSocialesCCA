package sv.CCA.Asistencia_API.dto;

import java.time.LocalDateTime;

public record PeriodoEscolarResponse(
    long id,
    LocalDateTime fechaInicio,
    LocalDateTime fechaFin, 
    boolean activo,
    LocalDateTime creadoEn
) {}
