package sv.CCA.Asistencia_API.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import sv.CCA.Asistencia_API.entity.NotificacionEnvio;

@Repository
public interface NotificacionEnvioRepository
        extends JpaRepository<NotificacionEnvio, Long> {

    List<NotificacionEnvio> findByNotificacion_Id(Long notificacionId);

    List<NotificacionEnvio> findByNotificacion_IdOrderByCreadoEnAsc(Long notificacionId);

    boolean existsByNotificacion_IdAndCanal(Long notificacionId, String canal);

    List<NotificacionEnvio> findByEstadoOrderByCreadoEnAsc(String estado);
}