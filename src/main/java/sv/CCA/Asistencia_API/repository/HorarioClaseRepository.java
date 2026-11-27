package sv.CCA.Asistencia_API.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sv.CCA.Asistencia_API.entity.HorarioClase;

@Repository
public interface HorarioClaseRepository extends JpaRepository<HorarioClase, Long> {
}