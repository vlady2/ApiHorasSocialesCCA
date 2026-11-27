package sv.CCA.Asistencia_API.dto;

import java.time.LocalDateTime;

public record EstudianteResponse(
    Long id,
    Long responsableid,
    String responsable,
    String nie,
    String nombres,
    String apellidos,
    LocalDateTime fechaNacimiento,
    String sexo,
    boolean activo
) {
}