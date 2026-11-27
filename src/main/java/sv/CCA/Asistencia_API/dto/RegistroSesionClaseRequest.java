package sv.CCA.Asistencia_API.dto;

import java.time.LocalDateTime;
import java.time.LocalTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RegistroSesionClaseRequest(
    LocalDateTime fecha, 
    LocalTime horaI,
    LocalTime horaF,

    @NotBlank(message = "Estados disponibles: PENDIENTE,REALIZADA,CANCELADA")
    String estado,

    @NotNull(message = "Debe seleccionar un horario")
    Long horarioId
) {
}
