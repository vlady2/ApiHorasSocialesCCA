package sv.CCA.Asistencia_API.dto;

import java.time.LocalDateTime;

public record AuditoriaGeneralResponse(
        Long id,
        Long usuarioId,
        String nombreUsuario,
        String accion,
        String entidad,
        String entidadId,
        String detalle,
        LocalDateTime fecha
) {
}