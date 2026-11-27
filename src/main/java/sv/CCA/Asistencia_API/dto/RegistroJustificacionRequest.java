package sv.CCA.Asistencia_API.dto;

import jakarta.validation.constraints.NotNull;

public record RegistroJustificacionRequest(
    @NotNull(message = "Debe agregar una descipcion")
    String descipcion,

    String docURL,
    
    @NotNull(message = "Estado disponibles PENDIENTE,APROBADA,RECHAZADA")
    String estado,

    @NotNull(message = "Debe seleccionar una asistencia")
    Long asistenciaId,

    @NotNull(message = "Debe seleccionar un estudiante")
    Long estudianteId,

    @NotNull(message = "Debe seleccionar un usuario")
    Long usuarioId
) {
}