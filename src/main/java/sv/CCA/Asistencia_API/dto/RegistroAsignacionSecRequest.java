package sv.CCA.Asistencia_API.dto;

import jakarta.validation.constraints.NotNull;

public record RegistroAsignacionSecRequest(

    @NotNull(message = "Debe seleccionar un docente")
    Long usuarioId,

    @NotNull(message = "Debe seleccionar una sección")
    Long seccionId,

    @NotNull(message = "Debe seleccionar un período escolar")
    Long periodoId

) {}