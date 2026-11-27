package sv.CCA.Asistencia_API.dto;

import java.time.LocalDateTime;

public record RegistroPeriodoEscolarRequest(
    LocalDateTime fechaInicio,

    LocalDateTime fechaFin,

    LocalDateTime creadoEn
) {
}
