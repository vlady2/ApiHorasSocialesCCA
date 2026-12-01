package sv.CCA.Asistencia_API.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record HorarioClaseResponse(
    Long id,
    Long seccionid,
    String seccion,
    Long periodoid,
    LocalDate periodo,
    Long ofertaid,
    String tSesion,
    String dia,
    LocalTime horaI,
    LocalTime horaF,
    boolean activo
) {
}