package sv.CCA.Asistencia_API.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegistroSeccionRequest(
    @NotBlank(message = "Nombre obligatorio")
    @Size(max = 80)
    String nombre,

    @NotBlank(message = "Grado obligatorio")
    @Size(max = 40)
    String grado,

    @NotNull(message = "Debe seleccionar un Nivel Educativo")
    Long nivelEducativoId
) {
}
