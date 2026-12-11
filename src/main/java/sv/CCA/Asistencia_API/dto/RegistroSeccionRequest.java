package sv.CCA.Asistencia_API.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegistroSeccionRequest(

    @Size(max = 80, message = "El nombre no puede superar los 80 caracteres")
    String nombre,

    @NotBlank(message = "Grado obligatorio")
    @Size(max = 40)
    String grado,

    @NotNull(message = "Debe seleccionar un Nivel Educativo")
    Long nivelEducativoId

) {
}