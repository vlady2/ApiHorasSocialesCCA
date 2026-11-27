package sv.CCA.Asistencia_API.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RegistroMatriculaRequest(
    @NotBlank(message = "Estado Disponibles: ACTIVA, RETIRADA, FINALIZADA")
    String estado,

    LocalDateTime fechaMatricula,
    
    @NotNull(message = "Debe seleccionar un estudiante")
    Long estudianteId,

    @NotNull(message = "Debe seleccionar una seccion")
    Long seccionId,

    @NotNull(message = "Debe seleccionar un periodo escolar")
    Long periodoId
) {
}