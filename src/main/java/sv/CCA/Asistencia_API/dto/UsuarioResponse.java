package sv.CCA.Asistencia_API.dto;

public record UsuarioResponse(
    Long id,
    Long rolId,
    String rol,
    String dui,
    String nombres,
    String apellidos,
    String nombreCompleto,
    String correo,
    String telefono,
    boolean activo,
    boolean debeCambiarPassword
) {
}
