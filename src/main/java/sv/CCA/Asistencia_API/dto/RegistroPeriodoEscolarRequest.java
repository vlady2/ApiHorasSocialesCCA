
package sv.CCA.Asistencia_API.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegistroPeriodoEscolarRequest(

    @NotBlank(message = "El nombre del periodo escolar es obligatorio")
    @Size(max = 80, message = "El nombre no puede superar los 80 caracteres")
    String nombre,

    @NotNull(message = "La fecha de inicio es obligatoria")
    LocalDate fechaInicio,

    @NotNull(message = "La fecha de fin es obligatoria")
    LocalDate fechaFin

) {}