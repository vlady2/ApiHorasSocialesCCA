package sv.CCA.Asistencia_API.dto;

import jakarta.validation.constraints.NotNull;

public record CambiarRolRequest(

    @NotNull(message = "El ID del rol es obligatorio")
    Long rolId

) {}