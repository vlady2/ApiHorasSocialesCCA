package sv.CCA.Asistencia_API.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sv.CCA.Asistencia_API.dto.RegistroEnvNotificacionRequest;
import sv.CCA.Asistencia_API.entity.EnvNotificacion;
import sv.CCA.Asistencia_API.entity.Notificacion;
import sv.CCA.Asistencia_API.repository.EnvNotificacionRepository;
import sv.CCA.Asistencia_API.repository.NotificacionRepository;

@Service
public class EnvNotificacionService {

    private final EnvNotificacionRepository envNotificacionRepository;
    private final NotificacionRepository notificacionRepository;

    public EnvNotificacionService(EnvNotificacionRepository envNotificacionRepository,
                            NotificacionRepository notificacionRepository) {
        this.envNotificacionRepository = envNotificacionRepository;
        this.notificacionRepository = notificacionRepository;
    }

    @Transactional(readOnly = true)
    public List<EnvNotificacion> listar() {
        return envNotificacionRepository.findAll();
    }

    @Transactional(readOnly = true)
    public EnvNotificacion buscarPorId(Long id) {
        return envNotificacionRepository.findById(id).orElse(null);
    }

    @Transactional
    public EnvNotificacion guardar(RegistroEnvNotificacionRequest solicitud) {

        Notificacion notificacion = notificacionRepository.findById(solicitud.notificacionId())
                .orElseThrow(() -> new IllegalArgumentException("La notificacion seleccionado no existe."));
        

        EnvNotificacion eNotificacion = new EnvNotificacion();
        eNotificacion.setNotificacion(notificacion);
        eNotificacion.setCanal(solicitud.canal());
        eNotificacion.setDestino(solicitud.destino());
        eNotificacion.setEstado(solicitud.estado());
        eNotificacion.setProveedorReferencia(solicitud.proveedorReferencia());
        eNotificacion.setRespuestoProveedor(solicitud.respuestaProveedor());
        eNotificacion.setIntentos(solicitud.intentos());
        eNotificacion.setEnviadoEn(solicitud.enviadoEn());

        return envNotificacionRepository.save(eNotificacion);
    }
}
