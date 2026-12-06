package sv.CCA.Asistencia_API.service;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sv.CCA.Asistencia_API.dto.RegistroMatriculaRequest;
import sv.CCA.Asistencia_API.dto.MatriculaResponse;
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
    private final AuditoriaGeneralService auditoriaGeneralService;

    public MatriculaService(
        MatriculaRepository matriculaRepository,
        EstudianteRepository estudianteRepository,
        SeccionRepository seccionRepository,
        PeriodoEscolarRepository periodoEscolarRepository,
        AuditoriaGeneralService auditoriaGeneralService) {

        this.matriculaRepository = matriculaRepository;
        this.estudianteRepository = estudianteRepository;
        this.seccionRepository = seccionRepository;
        this.periodoEscolarRepository = periodoEscolarRepository;
        this.auditoriaGeneralService = auditoriaGeneralService;
        }

    @Transactional
    public MatriculaResponse registrar(RegistroMatriculaRequest request) {

        Estudiante estudiante = obtenerEstudianteActivo(request.getEstudianteId());

        Seccion seccion = obtenerSeccionActiva(request.getSeccionId());

        PeriodoEscolar periodo = obtenerPeriodoActivo(request.getPeriodoId());

        //validarFechaMatricula(request.getFechaMatricula(), periodo);

        validarMatriculaExistente(
                request.getEstudianteId(),
                request.getPeriodoId(),
                null
        );

        Matricula matricula = new Matricula();

        matricula.setEstudiante(estudiante);
        matricula.setSeccion(seccion);
        matricula.setPeriodoEscolar(periodo);
        matricula.setFechaMatricula(request.getFechaMatricula());
        matricula.setEstado("ACTIVA");

        matricula = matriculaRepository.save(matricula);

        registrarAuditoria(
                "CREAR",
                matricula,
                "Se registró la matrícula del estudiante "
                        + estudiante.getNombres() + " "
                        + estudiante.getApellidos()
                        + " en la sección " + seccion.getNombre()
                        + " para el período escolar " + periodo.getNombre()
        );

        return convertirResponse(matricula);
    }

    @Transactional(readOnly = true)
    public List<MatriculaResponse> listar() {

        return matriculaRepository.findAllByOrderByFechaMatriculaDesc()
                .stream()
                .map(this::convertirResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public MatriculaResponse buscarPorId(Long id) {

        Matricula matricula = obtenerMatricula(id);

        return convertirResponse(matricula);
    }

    @Transactional
    public MatriculaResponse actualizar(Long id, RegistroMatriculaRequest request) {

        Matricula matricula = obtenerMatricula(id);

        String datosAnteriores =
                "Estudiante: " + matricula.getEstudiante().getNombres()
                + " " + matricula.getEstudiante().getApellidos()
                + ", sección: " + matricula.getSeccion().getNombre()
                + ", período: " + matricula.getPeriodoEscolar().getNombre();

        if (!matricula.getEstado().equals("ACTIVA")) {
            throw new IllegalArgumentException(
                    "Solo se pueden actualizar matrículas activas");
        }

        Estudiante estudiante = obtenerEstudianteActivo(request.getEstudianteId());

        Seccion seccion = obtenerSeccionActiva(request.getSeccionId());

        PeriodoEscolar periodo = obtenerPeriodoActivo(request.getPeriodoId());

        //validarFechaMatricula(request.getFechaMatricula(), periodo);

        validarMatriculaExistente(
                request.getEstudianteId(),
                request.getPeriodoId(),
                id
        );

        matricula.setEstudiante(estudiante);
        matricula.setSeccion(seccion);
        matricula.setPeriodoEscolar(periodo);
        matricula.setFechaMatricula(request.getFechaMatricula());

        matricula = matriculaRepository.save(matricula);

        registrarAuditoria(
                "MODIFICAR",
                matricula,
                "Se modificó la matrícula con ID "
                        + matricula.getId()
                        + ". Datos anteriores: " + datosAnteriores
                        + ". Nueva sección: " + seccion.getNombre()
                        + ". Nuevo estudiante: "
                        + estudiante.getNombres() + " "
                        + estudiante.getApellidos()
        );

        return convertirResponse(matricula);
    }

    @Transactional
    public MatriculaResponse cambiarEstado(Long id, String nuevoEstado) {

        Matricula matricula = obtenerMatricula(id);

        String estadoActual = matricula.getEstado();

        boolean cambioPermitido =
                (estadoActual.equals("ACTIVA")
                        && (nuevoEstado.equals("RETIRADA")
                        || nuevoEstado.equals("FINALIZADA")))
                ||
                (estadoActual.equals("RETIRADA")
                        && nuevoEstado.equals("FINALIZADA"));

        if (!cambioPermitido) {
            throw new IllegalArgumentException(
                    "No se permite cambiar el estado de "
                    + estadoActual + " a " + nuevoEstado);
        }

        matricula.setEstado(nuevoEstado);

        matricula = matriculaRepository.save(matricula);

        registrarAuditoria(
                "CAMBIAR_ESTADO",
                matricula,
                "Se cambió el estado de la matrícula "
                        + matricula.getId()
                        + " del estudiante "
                        + matricula.getEstudiante().getNombres() + " "
                        + matricula.getEstudiante().getApellidos()
                        + ". Estado anterior: " + estadoActual
                        + ". Estado nuevo: " + nuevoEstado
        );

        return convertirResponse(matricula);
    }

    @Transactional(readOnly = true)
    public List<MatriculaResponse> listarPorEstudiante(Long estudianteId) {

        if (!estudianteRepository.existsById(estudianteId)) {
            throw new IllegalArgumentException(
                    "No se encontró el estudiante con ID: " + estudianteId);
        }

        return matriculaRepository
                .findByEstudiante_IdOrderByFechaMatriculaDesc(estudianteId)
                .stream()
                .map(this::convertirResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MatriculaResponse> listarPorSeccionYPeriodo(
            Long seccionId, Long periodoId) {

        return matriculaRepository
                .findBySeccion_IdAndPeriodo_IdOrderByFechaMatriculaDesc(
                        seccionId, periodoId)
                .stream()
                .map(this::convertirResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MatriculaResponse> listarPorPeriodo(Long periodoId) {

        if (!periodoEscolarRepository.existsById(periodoId)) {
            throw new IllegalArgumentException(
                    "No se encontró el período escolar con ID: " + periodoId);
        }

        return matriculaRepository
                .findByPeriodo_IdOrderByFechaMatriculaDesc(periodoId)
                .stream()
                .map(this::convertirResponse)
                .toList();
    }

    private void registrarAuditoria(
        String accion,
        Matricula matricula,
        String detalle) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        auditoriaGeneralService.registrar(
                authentication,
                accion,
                "MATRICULA",
                matricula.getId().toString(),
                detalle
        );
    }

    private Matricula obtenerMatricula(Long id) {

        return matriculaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró la matrícula con ID: " + id));
    }

    private Estudiante obtenerEstudianteActivo(Long id) {

        Estudiante estudiante = estudianteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el estudiante con ID: " + id));

        if (!estudiante.getActivo()) {
            throw new IllegalArgumentException(
                    "El estudiante seleccionado está desactivado");
        }

        return estudiante;
    }

    private Seccion obtenerSeccionActiva(Long id) {

        Seccion seccion = seccionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró la sección con ID: " + id));

        if (!seccion.getActivo()) {
            throw new IllegalArgumentException(
                    "La sección seleccionada está desactivada");
        }

        return seccion;
    }

    private PeriodoEscolar obtenerPeriodoActivo(Long id) {

        PeriodoEscolar periodo = periodoEscolarRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el período escolar con ID: " + id));

        if (!periodo.getActivo()) {
            throw new IllegalArgumentException(
                    "El período escolar seleccionado está desactivado");
        }

        return periodo;
    }

    /*private void validarFechaMatricula(
            java.time.LocalDate fecha, PeriodoEscolar periodo) {

        if (fecha.isBefore(periodo.getFechaInicio())
                || fecha.isAfter(periodo.getFechaFin())) {

            throw new IllegalArgumentException(
                    "La fecha de matrícula debe estar dentro del período escolar");
        }
    }*/

    private void validarMatriculaExistente(
            Long estudianteId, Long periodoId, Long matriculaId) {

        boolean existe;

        if (matriculaId == null) {
            existe = matriculaRepository
                    .existsByEstudiante_IdAndPeriodo_Id(estudianteId, periodoId);
        } else {
            existe = matriculaRepository
                    .existsByEstudiante_IdAndPeriodo_IdAndIdNot(
                            estudianteId, periodoId, matriculaId);
        }

        if (existe) {
            throw new IllegalArgumentException(
                    "El estudiante ya tiene una matrícula registrada "
                    + "en este período escolar");
        }
    }

    private MatriculaResponse convertirResponse(Matricula matricula) {

        Estudiante estudiante = matricula.getEstudiante();
        Seccion seccion = matricula.getSeccion();
        PeriodoEscolar periodo = matricula.getPeriodoEscolar();

        return new MatriculaResponse(
                matricula.getId(),
                estudiante.getId(),
                estudiante.getNie(),
                estudiante.getNombres(),
                estudiante.getApellidos(),
                seccion.getId(),
                seccion.getNombre(),
                seccion.getGrado(),
                seccion.getNivelEducativo().getNombre(),
                periodo.getId(),
                periodo.getNombre(),
                matricula.getFechaMatricula(),
                matricula.getEstado()
        );
    }
}