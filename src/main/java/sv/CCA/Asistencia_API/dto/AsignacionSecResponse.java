package sv.CCA.Asistencia_API.dto;

import java.time.LocalDate;

public record AsignacionSecResponse(
    Long id,
    Long usuarioId,
    String docente,
    Long seccionId,
    String seccion,
    String grado,
    Long periodoId,
    String periodo,
    LocalDate fechaAsignacion,
    boolean activo
) {}