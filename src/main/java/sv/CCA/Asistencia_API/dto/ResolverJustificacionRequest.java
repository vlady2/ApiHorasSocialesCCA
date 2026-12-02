package sv.CCA.Asistencia_API.dto;

import jakarta.validation.constraints.Size;

public record ResolverJustificacionRequest(

    @Size(max = 500, message = "La observación no puede superar 500 caracteres")
    String observacionRevision

) {
}