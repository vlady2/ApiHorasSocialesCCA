package sv.CCA.Asistencia_API.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegistroEstudianteRequest(
    @Size(max = 30)
    String nie,

    @NotBlank(message = "Los nombres son obligatorios")
    @Size(max = 100)
    String nombres,

    @NotBlank(message = "Los apellidos son obligatorios")
    @Size(max = 100)
    String apellidos,

    LocalDateTime fechaNacimiento,

    @Size(max = 20)
    String sexo,

    @NotNull(message = "Debe seleccionar un responsable")
    Long responsableId
) {
}

