package sv.CCA.Asistencia_API.dto;

public record SeccionResponse(
    Long id,
    Long nivelEducatidoId,
    String nivelEducativo,
    String nombre,
    String grado,
    boolean activo
) {
}