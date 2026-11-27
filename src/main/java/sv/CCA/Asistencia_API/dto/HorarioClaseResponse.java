package sv.CCA.Asistencia_API.dto;

import java.time.LocalDateTime;
import java.time.LocalTime;

public record HorarioClaseResponse(
    Long id,
    Long seccionid,
    String seccion,
    Long periodoid,
    LocalDateTime periodo,
    Long ofertaid,
    String tSesion,
    String dia,
    LocalTime horaI,
    LocalTime horaF,
    boolean activo
) {
}