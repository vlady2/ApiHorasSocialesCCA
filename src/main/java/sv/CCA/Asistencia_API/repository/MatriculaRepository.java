package sv.CCA.Asistencia_API.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import sv.CCA.Asistencia_API.entity.Matricula;

@Repository
public interface MatriculaRepository extends JpaRepository<Matricula, Long> {

    boolean existsByEstudiante_IdAndPeriodo_Id(Long estudianteId, Long periodoId);

    boolean existsByEstudiante_IdAndPeriodo_IdAndIdNot(
            Long estudianteId, Long periodoId, Long id);

    List<Matricula> findAllByOrderByFechaMatriculaDesc();

    List<Matricula> findByEstudiante_IdOrderByFechaMatriculaDesc(Long estudianteId);

    List<Matricula> findBySeccion_IdAndPeriodo_IdOrderByFechaMatriculaDesc(
            Long seccionId, Long periodoId);

    List<Matricula> findByPeriodo_IdOrderByFechaMatriculaDesc(Long periodoId);

    @Query("""
        SELECT COUNT(m) > 0
        FROM Matricula m
        WHERE m.estudiante.id = :estudianteId
        AND m.seccion.id = :seccionId
        AND m.periodo.id = :periodoId
        AND m.estado = 'ACTIVA'
    """)
    boolean tieneMatriculaActiva(
        @Param("estudianteId") Long estudianteId,
        @Param("seccionId") Long seccionId,
        @Param("periodoId") Long periodoId
    );
}