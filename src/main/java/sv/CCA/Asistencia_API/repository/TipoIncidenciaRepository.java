package sv.CCA.Asistencia_API.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sv.CCA.Asistencia_API.entity.TipoIncidencia;

@Repository
public interface TipoIncidenciaRepository extends JpaRepository<TipoIncidencia, Long> {
    boolean existsByNivelGravedad(String nivelGravedad);
}
