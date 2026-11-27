package sv.CCA.Asistencia_API.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sv.CCA.Asistencia_API.dto.RegistroEstudianteRequest;
import sv.CCA.Asistencia_API.entity.Estudiante;
import sv.CCA.Asistencia_API.entity.Responsable;
import sv.CCA.Asistencia_API.repository.EstudianteRepository;
import sv.CCA.Asistencia_API.repository.ResponsableRepository;

@Service
public class EstudianteService {

    private final EstudianteRepository estudianteRepository;
    private final ResponsableRepository responsableRepository;

    public EstudianteService(EstudianteRepository estudianteRepository,
                          ResponsableRepository responsableRepository) {
        this.estudianteRepository = estudianteRepository;
        this.responsableRepository = responsableRepository;
    }

    @Transactional(readOnly = true)
    public List<Estudiante> listar() {
        return estudianteRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Estudiante buscarPorId(Long id) {
        return estudianteRepository.findById(id).orElse(null);
    }

    @Transactional
    public Estudiante guardar(RegistroEstudianteRequest solicitud) {
        
        if (solicitud.nie() != null && !solicitud.nie().isBlank()
                && estudianteRepository.existsByNie(solicitud.nie().trim())) {
            throw new IllegalArgumentException("El NIE ya está registrado.");
        }

        Responsable responsable = responsableRepository.findById(solicitud.responsableId())
                .orElseThrow(() -> new IllegalArgumentException("El responsable seleccionado no existe."));

        Estudiante estudiante = new Estudiante();
        estudiante.setResponsable(responsable);
        estudiante.setNie(solicitud.nie() == null || solicitud.nie().isBlank() ? null : solicitud.nie().trim());
        estudiante.setNombres(solicitud.nombres().trim());
        estudiante.setApellidos(solicitud.apellidos().trim());
        estudiante.setFechaNacimiento(solicitud.fechaNacimiento());
        estudiante.setSexo(solicitud.sexo());
        estudiante.setActivo(true);
        
        return estudianteRepository.save(estudiante);
    }
}