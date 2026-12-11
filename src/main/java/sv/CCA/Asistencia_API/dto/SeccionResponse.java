package sv.CCA.Asistencia_API.dto;

public record SeccionResponse(
    Long id,
    Long nivelEducativoId,
    String nivelEducativo,
    String nombre,
    String grado,
    boolean activo
) {
}