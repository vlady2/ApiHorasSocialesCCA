
package sv.CCA.Asistencia_API.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CambiarPasswordRequest(

    @NotBlank(message = "La contraseña actual es obligatoria")
    String passwordActual,

    @NotBlank(message = "La nueva contraseña es obligatoria")
    @Size(min = 8, max = 128,
          message = "La nueva contraseña debe tener entre 8 y 128 caracteres")
    String passwordNueva

) {
}