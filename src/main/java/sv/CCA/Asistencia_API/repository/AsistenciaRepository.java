package sv.CCA.Asistencia_API.repository;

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
}