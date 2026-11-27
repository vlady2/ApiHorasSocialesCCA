package sv.CCA.Asistencia_API.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sv.CCA.Asistencia_API.dto.RegistroNotificacionRequest;
import sv.CCA.Asistencia_API.entity.Asistencia;
import sv.CCA.Asistencia_API.entity.Estudiante;
import sv.CCA.Asistencia_API.entity.Incidencia;
import sv.CCA.Asistencia_API.entity.Notificacion;
import sv.CCA.Asistencia_API.entity.Responsable;
import sv.CCA.Asistencia_API.entity.SesionClase;
import sv.CCA.Asistencia_API.repository.AsistenciaRepository;
import sv.CCA.Asistencia_API.repository.EstudianteRepository;
import sv.CCA.Asistencia_API.repository.IncidenciaRepository;
import sv.CCA.Asistencia_API.repository.NotificacionRepository;
import sv.CCA.Asistencia_API.repository.ResponsableRepository;
import sv.CCA.Asistencia_API.repository.SesionClaseRepository;

@Service
public class NotificacionService {

    private final NotificacionRepository notificacionRepository;
    private final EstudianteRepository estudianteRepository;
    private final ResponsableRepository responsableRepository;
    private final AsistenciaRepository asistenciaRepository;
    private final IncidenciaRepository incidenciaRepository;
    private final SesionClaseRepository sesionClaseRepository;

    public NotificacionService(NotificacionRepository notificacionRepository,
                                EstudianteRepository estudianteRepository,
                                ResponsableRepository responsableRepository,
                                AsistenciaRepository asistenciaRepository,
                                IncidenciaRepository incidenciaRepository,
                                SesionClaseRepository sesionClaseRepository) {
        this.notificacionRepository = notificacionRepository;
        this.estudianteRepository = estudianteRepository;
        this.responsableRepository = responsableRepository;
        this.asistenciaRepository = asistenciaRepository;
        this.incidenciaRepository = incidenciaRepository;
        this.sesionClaseRepository = sesionClaseRepository;
    }

    @Transactional(readOnly = true)
    public List<Notificacion> listar() {
        return notificacionRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Notificacion buscarPorId(Long id) {
        return notificacionRepository.findById(id).orElse(null);
    }

    @Transactional
    public Notificacion guardar(RegistroNotificacionRequest solicitud) {

        Estudiante estudiante = estudianteRepository.findById(solicitud.estudianteId())
                .orElseThrow(() -> new IllegalArgumentException("El estudiante seleccionado no existe."));
        
        Responsable responsable = responsableRepository.findById(solicitud.responsableId())
                .orElseThrow(() -> new IllegalArgumentException("El responsable seleccionado no existe."));
        
        Asistencia asistencia = asistenciaRepository.findById(solicitud.asistenciaId())
                .orElseThrow(() -> new IllegalArgumentException("La asistencia seleccionado no existe."));
        
        Incidencia incidencia = incidenciaRepository.findById(solicitud.incidenciaId())
                .orElseThrow(() -> new IllegalArgumentException("La incidencia seleccionado no existe."));

        SesionClase sesionClase = sesionClaseRepository.findById(solicitud.sesioId())
                .orElseThrow(() -> new IllegalArgumentException("La sesion seleccionado no existe."));

        Notificacion notificacion = new Notificacion();
        notificacion.setEstudiante(estudiante);
        notificacion.setResponsable(responsable);
        notificacion.setAsistencia(asistencia);
        notificacion.setIncidencia(incidencia);
        notificacion.setSesion(sesionClase);
        notificacion.setEvento(solicitud.evento());
        notificacion.setMensaje(solicitud.mensaje());
        return notificacionRepository.save(notificacion);
    }
}