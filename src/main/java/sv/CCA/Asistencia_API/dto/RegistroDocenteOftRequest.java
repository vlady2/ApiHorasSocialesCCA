package sv.CCA.Asistencia_API.dto;

import jakarta.validation.constraints.NotNull;

public record RegistroDocenteOftRequest(

    @NotNull(message = "Debe seleccionar un docente")
    Long usuarioId,

    @NotNull(message = "Debe seleccionar una oferta de asignatura")
    Long ofertaId

) {
}