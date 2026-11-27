package sv.CCA.Asistencia_API.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sv.CCA.Asistencia_API.dto.RegistroConfNotificacionRequest;
import sv.CCA.Asistencia_API.entity.ConfNotificacion;
import sv.CCA.Asistencia_API.repository.ConfNotificacionRepository;

@Service
public class ConfNotificacionService {

    private final ConfNotificacionRepository confNotificacionRepository;

    public ConfNotificacionService(ConfNotificacionRepository confNotificacionRepository) {
        this.confNotificacionRepository = confNotificacionRepository;
    }

    @Transactional(readOnly = true)
    public List<ConfNotificacion> listar() {
        return confNotificacionRepository.findAll();
    }

    @Transactional(readOnly = true)
    public ConfNotificacion buscarPorId(Long id) {
        return confNotificacionRepository.findById(id).orElse(null);
    }

    @Transactional
    public ConfNotificacion guardar(RegistroConfNotificacionRequest solicitud) {

        ConfNotificacion cNotificacion = new ConfNotificacion();
        cNotificacion.setEvento(solicitud.evento());
        cNotificacion.setCanal(solicitud.canal());
        cNotificacion.setHabilitada(true);

        return confNotificacionRepository.save(cNotificacion);
    }
}