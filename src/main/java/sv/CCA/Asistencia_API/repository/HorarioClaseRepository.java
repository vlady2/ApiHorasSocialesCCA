package sv.CCA.Asistencia_API.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import sv.CCA.Asistencia_API.entity.HorarioClase;

@Repository
public interface HorarioClaseRepository extends JpaRepository<HorarioClase, Long> {

    @Query("""
        SELECT CASE WHEN COUNT(h) > 0 THEN true ELSE false END
        FROM HorarioClase h
        WHERE h.seccion.id = :seccionId
        AND h.periodo.id = :periodoId
        AND h.diaSemana = :diaSemana
        AND h.activo = true
        AND h.horaInicio < :horaFin
        AND h.horaFin > :horaInicio
    """)
    boolean existeCruceHorario(
        @Param("seccionId") Long seccionId,
        @Param("periodoId") Long periodoId,
        @Param("diaSemana") Integer diaSemana,
        @Param("horaInicio") java.time.LocalTime horaInicio,
        @Param("horaFin") java.time.LocalTime horaFin
    );

    @Query("""
        SELECT CASE WHEN COUNT(h) > 0 THEN true ELSE false END
        FROM HorarioClase h
        WHERE h.seccion.id = :seccionId
        AND h.periodo.id = :periodoId
        AND h.diaSemana = :diaSemana
        AND h.id <> :id
        AND h.activo = true
        AND h.horaInicio < :horaFin
        AND h.horaFin > :horaInicio
    """)
    boolean existeCruceHorarioExcluyendo(
        @Param("seccionId") Long seccionId,
        @Param("periodoId") Long periodoId,
        @Param("diaSemana") Integer diaSemana,
        @Param("horaInicio") java.time.LocalTime horaInicio,
        @Param("horaFin") java.time.LocalTime horaFin,
        @Param("id") Long id
    );
}