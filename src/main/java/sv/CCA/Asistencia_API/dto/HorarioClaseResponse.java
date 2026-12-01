package sv.CCA.Asistencia_API.dto;

import java.time.LocalTime;

public record HorarioClaseResponse(

    Long id,
    Long seccionId,
    String seccion,
    Long periodoId,
    String periodo,
    Long ofertaId,
    String asignatura,
    String tipoSesion,
    Integer diaSemana,
    LocalTime horaInicio,
    LocalTime horaFin,
    boolean activo

) {}