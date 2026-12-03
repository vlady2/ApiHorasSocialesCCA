package sv.CCA.Asistencia_API.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import sv.CCA.Asistencia_API.entity.Incidencia;

@Repository
public interface IncidenciaRepository
    extends JpaRepository<Incidencia, Long> {

    List<Incidencia> findAllByOrderByFechaIncidenciaDesc();

}