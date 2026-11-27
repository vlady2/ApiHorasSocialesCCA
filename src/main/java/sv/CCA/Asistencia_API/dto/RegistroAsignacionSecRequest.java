package sv.CCA.Asistencia_API.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;

public record RegistroAsignacionSecRequest(
    LocalDateTime fechaAsignacion,
    
    @NotNull(message = "Debe seleccionar un profesor")
    Long usuarioId,

    @NotNull(message = "Debe seleccionar una seccion")
    Long seccionId,

    @NotNull(message = "Debe seleccionar un periodo escolar")
    Long periodoId
) {
}