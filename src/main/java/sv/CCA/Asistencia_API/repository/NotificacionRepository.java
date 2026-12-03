package sv.CCA.Asistencia_API.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import sv.CCA.Asistencia_API.entity.Notificacion;

@Repository
public interface NotificacionRepository
        extends JpaRepository<Notificacion, Long> {

    List<Notificacion> findAllByOrderByCreadaEnDesc();

    List<Notificacion> findByEstudiante_IdOrderByCreadaEnDesc(Long estudianteId);

    List<Notificacion> findByResponsable_IdOrderByCreadaEnDesc(Long responsableId);

    List<Notificacion> findByEventoOrderByCreadaEnDesc(String evento);

    boolean existsBySesion_IdAndEventoAndUsuarioDestino_Id(
        Long sesionId,
        String evento,
        Long usuarioDestinoId
    );
}