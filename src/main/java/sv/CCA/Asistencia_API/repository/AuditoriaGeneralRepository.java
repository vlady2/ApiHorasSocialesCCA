package sv.CCA.Asistencia_API.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import sv.CCA.Asistencia_API.entity.AuditoriaGeneral;

@Repository
public interface AuditoriaGeneralRepository
        extends JpaRepository<AuditoriaGeneral, Long> {

    @Query("""
        SELECT a
        FROM AuditoriaGeneral a
        JOIN FETCH a.usuario u
        WHERE (:usuarioId IS NULL OR u.id = :usuarioId)
        AND (:accion IS NULL OR a.accion = :accion)
        AND (:entidad IS NULL OR a.entidad = :entidad)
        AND (:fechaInicio IS NULL OR a.fecha >= :fechaInicio)
        AND (:fechaFin IS NULL OR a.fecha <= :fechaFin)
        ORDER BY a.fecha DESC
    """)
    List<AuditoriaGeneral> buscar(
            @Param("usuarioId") Long usuarioId,
            @Param("accion") String accion,
            @Param("entidad") String entidad,
            @Param("fechaInicio") LocalDateTime fechaInicio,
            @Param("fechaFin") LocalDateTime fechaFin
    );
}