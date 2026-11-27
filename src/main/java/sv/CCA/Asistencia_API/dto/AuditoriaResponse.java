package sv.CCA.Asistencia_API.dto;

import java.time.LocalDateTime;

public record AuditoriaResponse(
    Long id,
    Long asistenciaId,
    String asitencia,
    String estAnterior,
    String estNuevo,
    String obsAnterior,
    String obsNuevo,
    String motivoCambio,
    Long usuarioId,
    String usuario,
    LocalDateTime cambiadoEn
) {
}