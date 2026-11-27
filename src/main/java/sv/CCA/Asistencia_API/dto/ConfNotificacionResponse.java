package sv.CCA.Asistencia_API.dto;

public record ConfNotificacionResponse(
    Long id,
    String evento,
    String canal,
    boolean habilitada
) {
}