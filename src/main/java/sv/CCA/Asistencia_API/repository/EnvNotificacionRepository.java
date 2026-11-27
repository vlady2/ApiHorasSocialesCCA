package sv.CCA.Asistencia_API.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import sv.CCA.Asistencia_API.entity.EnvNotificacion;

@Repository
public interface EnvNotificacionRepository extends JpaRepository<EnvNotificacion, Long> {
}