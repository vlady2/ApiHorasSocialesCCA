
package sv.CCA.Asistencia_API.dto;

public record OfertaAsgResponse(
    Long id,
    Long asignaturaId,
    String asignatura,
    Long seccionId,
    String seccion,
    Long periodoId,
    boolean activa
) {
}