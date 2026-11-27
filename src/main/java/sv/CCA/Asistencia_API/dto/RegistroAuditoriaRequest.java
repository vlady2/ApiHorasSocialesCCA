package sv.CCA.Asistencia_API.dto;

import jakarta.validation.constraints.NotNull;

public record RegistroAuditoriaRequest(
    String estadoAnterior,
    String estadoNuevo,
    String observacionAnterior,
    String observacionNueva,
    String motivo,
    @NotNull(message = "Debe seleccionar un asistencia")
    Long asistenciaId,

    @NotNull(message = "Debe seleccionar un usuario")
    Long usuarioId
) {
}
