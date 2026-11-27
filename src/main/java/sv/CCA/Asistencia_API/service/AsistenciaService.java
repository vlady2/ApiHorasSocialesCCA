package sv.CCA.Asistencia_API.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sv.CCA.Asistencia_API.dto.RegistroAsistenciaRequest;
import sv.CCA.Asistencia_API.entity.Asistencia;
import sv.CCA.Asistencia_API.entity.Estudiante;
import sv.CCA.Asistencia_API.entity.SesionClase;
import sv.CCA.Asistencia_API.entity.Usuario;
import sv.CCA.Asistencia_API.repository.AsistenciaRepository;
import sv.CCA.Asistencia_API.repository.EstudianteRepository;
import sv.CCA.Asistencia_API.repository.SesionClaseRepository;
import sv.CCA.Asistencia_API.repository.UsuarioRepository;

@Service
public class AsistenciaService {

    private final AsistenciaRepository asistenciaRepository;
    private final SesionClaseRepository sesionClaseRepository;
    private final EstudianteRepository estudianteRepository;
    private final UsuarioRepository usuarioRepository;

    public AsistenciaService(AsistenciaRepository asistenciaRepository,
                            SesionClaseRepository sesionClaseRepository,
                            EstudianteRepository estudianteRepository,
                            UsuarioRepository usuarioRepository) {
        this.asistenciaRepository = asistenciaRepository;
        this.sesionClaseRepository = sesionClaseRepository;
        this.estudianteRepository = estudianteRepository;
        this.usuarioRepository = usuarioRepository;        
    }

    @Transactional(readOnly = true)
    public List<Asistencia> listar() {
        return asistenciaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Asistencia buscarPorId(Long id) {
        return asistenciaRepository.findById(id).orElse(null);
    }

    @Transactional
    public Asistencia guardar(RegistroAsistenciaRequest solicitud) {
        
        SesionClase sesionClase = sesionClaseRepository.findById(solicitud.sesionId())
                .orElseThrow(() -> new IllegalArgumentException("La sesion seleccionado no existe."));
        
        Estudiante estudiante = estudianteRepository.findById(solicitud.estudianteId())
                .orElseThrow(() -> new IllegalArgumentException("El estudiante seleccionado no existe."));

        Usuario usuario = usuarioRepository.findById(solicitud.usuarioId())
                .orElseThrow(() -> new IllegalArgumentException("El profesor seleccionado no existe."));

        Asistencia asistencia = new Asistencia();
        asistencia.setSesion(sesionClase);
        asistencia.setEstudiante(estudiante);
        asistencia.setEstado(solicitud.estado());
        asistencia.setObservacion(solicitud.observacion());
        asistencia.setUsuarioRegistra(usuario);

        return asistenciaRepository.save(asistencia);
    }
}