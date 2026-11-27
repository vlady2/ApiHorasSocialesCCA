package sv.CCA.Asistencia_API.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistroNivelEducativoRequest(
    @NotBlank(message = "Nombre obligatorio")
    @Size(max = 60)
    String nombre,

    @Size(max = 200)
    String descripcion
) {
}
