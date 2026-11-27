package sv.CCA.Asistencia_API.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistroAsignaturaRequest(
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100)
    String nombre,

    @NotBlank(message = "Codigo obligatorio")
    @Size(max = 30)
    String codigo,

    @Size(max = 200)
    String descripcion
) {
}