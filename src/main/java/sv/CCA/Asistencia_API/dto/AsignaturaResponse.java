package sv.CCA.Asistencia_API.dto;

public record AsignaturaResponse(
    Long id,
    String nombre, 
    String codigo,
    String descripcion, 
    boolean activa
) {}
