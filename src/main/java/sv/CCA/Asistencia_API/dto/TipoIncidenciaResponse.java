package sv.CCA.Asistencia_API.dto;

public record TipoIncidenciaResponse(
    Long id, 
    String nivelGravedad,
    boolean requiereContactoUrgente
) {}
