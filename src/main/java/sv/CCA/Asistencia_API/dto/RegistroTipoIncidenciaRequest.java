package sv.CCA.Asistencia_API.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistroTipoIncidenciaRequest(
    @NotBlank(message = "Nivel de gravedad obligatorio")
    @Size(max = 100)
    String nivelGravedad
) {
}