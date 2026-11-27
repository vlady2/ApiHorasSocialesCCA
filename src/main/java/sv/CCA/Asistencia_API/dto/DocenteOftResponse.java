package sv.CCA.Asistencia_API.dto;

import java.time.LocalDateTime;

public record DocenteOftResponse(
    Long id,
    Long usuarioId,
    String usuario,
    Long ofertaId,
    LocalDateTime fechaAsignacion,
    boolean activo
) {
}