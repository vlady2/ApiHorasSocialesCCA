package sv.CCA.Asistencia_API.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;

public record RegistroDocenteOftRequest(

    LocalDateTime fechaAsignacion,
    
    @NotNull(message = "Debe seleccionar un usuario")
    Long usuarioId,

    @NotNull(message = "Debe seleccionar una oferta")
    Long ofertaId
) {
}