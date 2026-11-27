package sv.CCA.Asistencia_API.dto;

import java.time.LocalDateTime;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RegistroIncidenciaRequest(
    @NotBlank(message = "Estados: REGISTRADA,EN_REVISION,ATENDIDA,CERRADA")
    String estado,

    String descripcion,

    LocalDateTime fechaIncidencia,
    
    @NotNull(message = "Debe seleccionar un estudiante")
    Long estudianteId,

    @NotNull(message = "Debe seleccionar un tipo de incidencia")
    Long tipoIncidenciaId,
    
    @NotNull(message = "Debe seleccionar una sesion")
    Long sesionId,

    @NotNull(message = "Debe seleccionar un usuario")
    Long usuarioId
) {
}