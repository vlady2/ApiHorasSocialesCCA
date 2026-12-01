package sv.CCA.Asistencia_API.dto;

import java.time.LocalTime;

import jakarta.validation.constraints.*;

public record RegistroHorarioClaseRequest(

    @NotNull(message = "Debe seleccionar una sección")
    Long seccionId,

    @NotNull(message = "Debe seleccionar un período escolar")
    Long periodoId,

    Long ofertaId,

    @NotBlank(message = "Debe seleccionar el tipo de sesión")
    @Pattern(
        regexp = "SECCION|ASIGNATURA",
        message = "El tipo de sesión debe ser SECCION o ASIGNATURA"
    )
    String tipoSesion,

    @NotNull(message = "Debe seleccionar el día de la semana")
    @Min(value = 1, message = "El día mínimo es 1 (lunes)")
    @Max(value = 7, message = "El día máximo es 7 (domingo)")
    Integer diaSemana,

    @NotNull(message = "Debe ingresar la hora de inicio")
    LocalTime horaInicio,

    @NotNull(message = "Debe ingresar la hora de finalización")
    LocalTime horaFin

) {}