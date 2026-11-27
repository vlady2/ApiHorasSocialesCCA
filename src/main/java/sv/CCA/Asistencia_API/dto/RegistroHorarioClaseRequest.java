package sv.CCA.Asistencia_API.dto;

import java.time.LocalTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RegistroHorarioClaseRequest(
    @NotBlank(message = "1 lunes ... 7 domingo")
    String diaSemana,

    @NotBlank(message = "Tipos disponibles SECCION,ASIGNATURA")
    String tipoSesion,

    LocalTime horaI,

    LocalTime horaF,

    @NotNull(message = "Debe seleccionar una seccion")
    Long seccionId,

    @NotNull(message = "Debe seleccionar un periodo")
    Long periodoId,
    
    @NotNull(message = "Debe seleccionar una oferta de asignacion")
    Long ofertaId
) {
}
