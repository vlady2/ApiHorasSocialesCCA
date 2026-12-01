package sv.CCA.Asistencia_API.dto;

import java.time.LocalDate;

public record DocenteOftResponse(
    Long id,
    Long usuarioId,
    String docente,
    Long ofertaId,
    String asignatura,
    String seccion,
    Long periodoId,
    LocalDate fechaAsignacion,
    boolean activo
) {
}