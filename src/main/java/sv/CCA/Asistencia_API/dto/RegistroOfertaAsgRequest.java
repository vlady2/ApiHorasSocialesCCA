
package sv.CCA.Asistencia_API.dto;

import jakarta.validation.constraints.NotNull;

public record RegistroOfertaAsgRequest(

    @NotNull(message = "Debe seleccionar una asignatura")
    Long asignaturaId,

    @NotNull(message = "Debe seleccionar una sección")
    Long seccionId,

    @NotNull(message = "Debe seleccionar un período escolar")
    Long periodoId

) {
}