package sv.CCA.Asistencia_API.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sv.CCA.Asistencia_API.dto.RegistroMatriculaRequest;
import sv.CCA.Asistencia_API.entity.Estudiante;
import sv.CCA.Asistencia_API.entity.Matricula;
import sv.CCA.Asistencia_API.entity.PeriodoEscolar;
import sv.CCA.Asistencia_API.entity.Seccion;
import sv.CCA.Asistencia_API.repository.EstudianteRepository;
import sv.CCA.Asistencia_API.repository.MatriculaRepository;
import sv.CCA.Asistencia_API.repository.PeriodoEscolarRepository;
import sv.CCA.Asistencia_API.repository.SeccionRepository;

@Service
public class MatriculaService {

    private final MatriculaRepository matriculaRepository;
    private final EstudianteRepository estudianteRepository;
    private final SeccionRepository seccionRepository;
    private final PeriodoEscolarRepository periodoEscolarRepository;

    public MatriculaService(MatriculaRepository matriculaRepository,
                            EstudianteRepository estudianteRepository,
                            SeccionRepository seccionRepository,
                            PeriodoEscolarRepository periodoEscolarRepository) {
        this.matriculaRepository = matriculaRepository;
        this.estudianteRepository = estudianteRepository;
        this.seccionRepository = seccionRepository;
        this.periodoEscolarRepository = periodoEscolarRepository;
    }

    @Transactional(readOnly = true)
    public List<Matricula> listar() {
        return matriculaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Matricula buscarPorId(Long id) {
        return matriculaRepository.findById(id).orElse(null);
    }

    @Transactional
    public Matricula guardar(RegistroMatriculaRequest solicitud) {

        Estudiante estudiante = estudianteRepository.findById(solicitud.estudianteId())
                .orElseThrow(() -> new IllegalArgumentException("El estudiante seleccionado no existe."));
        
        Seccion seccion = seccionRepository.findById(solicitud.seccionId())
                .orElseThrow(() -> new IllegalArgumentException("La seccion seleccionado no existe."));
        
        PeriodoEscolar periodoEscolar = periodoEscolarRepository.findById(solicitud.periodoId())
                .orElseThrow(() -> new IllegalArgumentException("El periodo seleccionado no existe."));

        Matricula matricula = new Matricula();
        matricula.setEstudiante(estudiante);;
        matricula.setSeccion(seccion);
        matricula.setPeriodoEscolar(periodoEscolar);
        matricula.setFechaMatricula(solicitud.fechaMatricula());
        matricula.setEstado(solicitud.estado());

        return matriculaRepository.save(matricula);
    }
}
