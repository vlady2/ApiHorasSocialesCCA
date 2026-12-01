
package sv.CCA.Asistencia_API.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistroAsignaturaRequest(

    @NotBlank(message = "El nombre de la asignatura es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
    String nombre,

    @Size(max = 30, message = "El código no puede superar los 30 caracteres")
    String codigo,

    @Size(max = 200, message = "La descripción no puede superar los 200 caracteres")
    String descripcion

) {}