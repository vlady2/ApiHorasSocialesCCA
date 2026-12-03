package sv.CCA.Asistencia_API.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import sv.CCA.Asistencia_API.entity.SesionClase;

@Repository
public interface SesionClaseRepository extends JpaRepository<SesionClase, Long> {

    boolean existsByHorario_IdAndFecha(Long horarioId, LocalDate fecha);

    boolean existsByHorario_IdAndFechaAndIdNot(
        Long horarioId,
        LocalDate fecha,
        Long id
    );

    List<SesionClase> findByEstadoAndFechaLessThanEqual(
        String estado,
        LocalDate fecha
    );
}