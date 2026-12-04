package sv.CCA.Asistencia_API.repository;

import java.time.LocalDate;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import sv.CCA.Asistencia_API.entity.Asistencia;

@Repository
public interface AsistenciaRepository extends JpaRepository<Asistencia, Long> {

    boolean existsBySesion_IdAndEstudiante_Id(
        Long sesionId,
        Long estudianteId
    );

    List<Asistencia> findBySesion_Id(Long sesionId);

    boolean existsBySesion_Id(Long sesionId);

    @Query("""
    SELECT a
    FROM Asistencia a
    JOIN FETCH a.sesion s
    JOIN FETCH s.horario h
    JOIN FETCH h.seccion sec
    LEFT JOIN FETCH h.oferta oferta
    JOIN FETCH a.estudiante e
    WHERE (:fechaInicio IS NULL OR s.fecha >= :fechaInicio)
    AND (:fechaFin IS NULL OR s.fecha <= :fechaFin)
    AND (:periodoId IS NULL OR h.periodo.id = :periodoId)
    AND (:seccionId IS NULL OR h.seccion.id = :seccionId)
    AND (:ofertaId IS NULL OR oferta.id = :ofertaId)
    AND (:estudianteId IS NULL OR e.id = :estudianteId)
    AND (
        :usuarioId IS NULL
        OR EXISTS (
            SELECT asignacion
            FROM AsignacionSec asignacion
            WHERE h.tipoSesion = 'SECCION'
            AND asignacion.usuario.id = :usuarioId
            AND asignacion.seccion.id = h.seccion.id
            AND asignacion.periodo.id = h.periodo.id
            AND asignacion.activo = true
        )
        OR EXISTS (
            SELECT docenteOferta
            FROM DocenteOft docenteOferta
            WHERE h.tipoSesion = 'ASIGNATURA'
            AND h.oferta IS NOT NULL
            AND docenteOferta.usuario.id = :usuarioId
            AND docenteOferta.oferta.id = h.oferta.id
            AND docenteOferta.activo = true
        )
    )
        ORDER BY s.fecha DESC, s.horaInicio DESC
    """)
    List<Asistencia> buscarParaReporte(
        @Param("fechaInicio") LocalDate fechaInicio,
        @Param("fechaFin") LocalDate fechaFin,
        @Param("periodoId") Long periodoId,
        @Param("seccionId") Long seccionId,
        @Param("ofertaId") Long ofertaId,
        @Param("estudianteId") Long estudianteId,
        @Param("usuarioId") Long usuarioId
    );
}