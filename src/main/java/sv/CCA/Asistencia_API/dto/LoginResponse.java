package sv.CCA.Asistencia_API.dto;

public record LoginResponse(
    String token,
    String tipo,
    long expiracion,
    Long usuarioId,
    String nombres,
    String apellidos,
    String correo,
    Long rolId,
    boolean debeCambiarPassword
) {}