package sv.CCA.Asistencia_API.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sv.CCA.Asistencia_API.dto.RegistroJustificacionRequest;
import sv.CCA.Asistencia_API.entity.Asistencia;
import sv.CCA.Asistencia_API.entity.Estudiante;
import sv.CCA.Asistencia_API.entity.Justificacion;
import sv.CCA.Asistencia_API.entity.Usuario;
import sv.CCA.Asistencia_API.repository.AsistenciaRepository;
import sv.CCA.Asistencia_API.repository.EstudianteRepository;
import sv.CCA.Asistencia_API.repository.JustificacionRepository;
import sv.CCA.Asistencia_API.repository.UsuarioRepository;

@Service
public class JustificacionService {

    private final JustificacionRepository justificacionRepository;
    private final AsistenciaRepository asistenciaRepository;
    private final EstudianteRepository estudianteRepository;
    private final UsuarioRepository usuarioRepository;

    public JustificacionService(JustificacionRepository justificacionRepository,
                            AsistenciaRepository asistenciaRepository,
                            EstudianteRepository estudianteRepository,
                            UsuarioRepository usuarioRepository) {
        this.justificacionRepository = justificacionRepository;
        this.asistenciaRepository = asistenciaRepository;
        this.estudianteRepository =estudianteRepository;
        this.usuarioRepository = usuarioRepository;

    }

    @Transactional(readOnly = true)
    public List<Justificacion> listar() {
        return justificacionRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Justificacion buscarPorId(Long id) {
        return justificacionRepository.findById(id).orElse(null);
    }

    @Transactional
    public Justificacion guardar(RegistroJustificacionRequest solicitud) {

        Usuario usuario = usuarioRepository.findById(solicitud.usuarioId())
                .orElseThrow(() -> new IllegalArgumentException("El usuario seleccionado no existe."));
        
        Asistencia asistencia = asistenciaRepository.findById(solicitud.asistenciaId())
                .orElseThrow(() -> new IllegalArgumentException("La asistencia seleccionado no existe."));
        
        Estudiante estudiante = estudianteRepository.findById(solicitud.estudianteId())
                .orElseThrow(() -> new IllegalArgumentException("El estudiante seleccionado no existe."));

        Justificacion justificacion = new Justificacion();
        justificacion.setAsistencia(asistencia);
        justificacion.setEstudianteSolicita(estudiante);
        justificacion.setDescripcion(solicitud.descipcion());
        justificacion.setDocURL(solicitud.docURL());
        justificacion.setEstado(solicitud.estado());
        justificacion.setUsuarioRevisa(usuario);

        return justificacionRepository.save(justificacion);
    }
}