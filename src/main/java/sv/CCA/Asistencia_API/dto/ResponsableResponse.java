package sv.CCA.Asistencia_API.dto;

public record ResponsableResponse(
    Long id,
    String nombres,
    String apellidos,
    String parentesco,
    String telefono,
    String correo,
    boolean activo
) {
}
