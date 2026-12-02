package sv.CCA.Asistencia_API.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import sv.CCA.Asistencia_API.entity.Matricula;

@Repository
public interface MatriculaRepository extends JpaRepository<Matricula, Long> {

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