package sv.CCA.Asistencia_API.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import sv.CCA.Asistencia_API.entity.AsignacionSec;

@Repository
public interface AsignacionSecRepository
        extends JpaRepository<AsignacionSec, Long> {

    // Verificar si una sección ya tiene un docente activo
    // durante un período escolar.
    boolean existsBySeccion_IdAndPeriodo_IdAndActivoTrue(
        Long seccionId,
        Long periodoId
    );

    // Verificar si existe otro docente activo en esa sección,
    // excluyendo la asignación que estamos actualizando.
    boolean existsBySeccion_IdAndPeriodo_IdAndActivoTrueAndIdNot(
        Long seccionId,
        Long periodoId,
        Long id
    );

    // Verificar si el docente ya tiene una asignación
    // para esa sección y período, aunque esté inactiva.
    boolean existsByUsuario_IdAndSeccion_IdAndPeriodo_Id(
        Long usuarioId,
        Long seccionId,
        Long periodoId
    );

    boolean existsByUsuario_IdAndSeccion_IdAndPeriodo_IdAndIdNot(
        Long usuarioId,
        Long seccionId,
        Long periodoId,
        Long id
    );

    // Verificar si un docente tiene asignación activa.
    @Query("""
        SELECT COUNT(a) > 0
        FROM AsignacionSec a
        WHERE a.usuario.id = :usuarioId
        AND a.seccion.id = :seccionId
        AND a.periodo.id = :periodoId
        AND a.activo = true
    """)
    boolean tieneAsignacionActiva(
        @Param("usuarioId") Long usuarioId,
        @Param("seccionId") Long seccionId,
        @Param("periodoId") Long periodoId
    );
}