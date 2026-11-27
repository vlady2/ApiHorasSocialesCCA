package sv.CCA.Asistencia_API.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sv.CCA.Asistencia_API.dto.RegistroIncidenciaRequest;
import sv.CCA.Asistencia_API.entity.Estudiante;
import sv.CCA.Asistencia_API.entity.Incidencia;
import sv.CCA.Asistencia_API.entity.SesionClase;
import sv.CCA.Asistencia_API.entity.TipoIncidencia;
import sv.CCA.Asistencia_API.entity.Usuario;
import sv.CCA.Asistencia_API.repository.EstudianteRepository;
import sv.CCA.Asistencia_API.repository.IncidenciaRepository;
import sv.CCA.Asistencia_API.repository.SesionClaseRepository;
import sv.CCA.Asistencia_API.repository.TipoIncidenciaRepository;
import sv.CCA.Asistencia_API.repository.UsuarioRepository;

@Service
public class IncidenciaService {

    private final IncidenciaRepository incidenciaRepository;
    private final EstudianteRepository estudianteRepository;
    private final TipoIncidenciaRepository tipoIncidenciaRepository;
    private final SesionClaseRepository sesionClaseRepository;
    private final UsuarioRepository usuarioRepository;

    public IncidenciaService(IncidenciaRepository incidenciaRepository,
                                EstudianteRepository estudianteRepository,
                                TipoIncidenciaRepository tipoIncidenciaRepository,
                                SesionClaseRepository sesionClaseRepository,
                                UsuarioRepository usuarioRepository) {
        this.incidenciaRepository = incidenciaRepository;
        this.estudianteRepository = estudianteRepository;
        this.tipoIncidenciaRepository = tipoIncidenciaRepository;
        this.sesionClaseRepository = sesionClaseRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<Incidencia> listar() {
        return incidenciaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Incidencia buscarPorId(Long id) {
        return incidenciaRepository.findById(id).orElse(null);
    }

    @Transactional
    public Incidencia guardar(RegistroIncidenciaRequest solicitud) {

        Estudiante estudiante = estudianteRepository.findById(solicitud.estudianteId())
                .orElseThrow(() -> new IllegalArgumentException("El estudiante seleccionado no existe."));

        TipoIncidencia tIncidencia = tipoIncidenciaRepository.findById(solicitud.tipoIncidenciaId())
                .orElseThrow(() -> new IllegalArgumentException("El tipo de incidencia seleccionado no existe."));

        SesionClase sClase = sesionClaseRepository.findById(solicitud.sesionId())
                .orElseThrow(() -> new IllegalArgumentException("La sesion seleccionado no existe."));

        Usuario usuario = usuarioRepository.findById(solicitud.usuarioId())
                .orElseThrow(() -> new IllegalArgumentException("El usuario seleccionado no existe."));
        
        Incidencia incidencia = new Incidencia();
        incidencia.setEstudiante(estudiante);
        incidencia.setTipIncidencia(tIncidencia);
        incidencia.setSesion(sClase);
        incidencia.setUsuarioRegistra(usuario);
        incidencia.setDescripcion(solicitud.descripcion());
        incidencia.setFechaIncidencia(solicitud.fechaIncidencia());
        incidencia.setEstado(solicitud.estado());

        return incidenciaRepository.save(incidencia);
    }
}