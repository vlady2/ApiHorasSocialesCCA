package sv.CCA.Asistencia_API.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.Authentication;

import sv.CCA.Asistencia_API.dto.RegistroAsistenciaRequest;
import sv.CCA.Asistencia_API.dto.ActualizarAsistenciaRequest;
import sv.CCA.Asistencia_API.entity.Asistencia;
import sv.CCA.Asistencia_API.entity.Auditoria;
import sv.CCA.Asistencia_API.entity.Estudiante;
import sv.CCA.Asistencia_API.entity.HorarioClase;
import sv.CCA.Asistencia_API.entity.SesionClase;
import sv.CCA.Asistencia_API.entity.Usuario;
import sv.CCA.Asistencia_API.repository.AsistenciaRepository;
import sv.CCA.Asistencia_API.repository.AuditoriaRepository;
import sv.CCA.Asistencia_API.repository.EstudianteRepository;
import sv.CCA.Asistencia_API.repository.SesionClaseRepository;
import sv.CCA.Asistencia_API.repository.UsuarioRepository;
import sv.CCA.Asistencia_API.repository.MatriculaRepository;
import sv.CCA.Asistencia_API.repository.AsignacionSecRepository;
import sv.CCA.Asistencia_API.repository.DocenteOftRepository;
import sv.CCA.Asistencia_API.service.AuditoriaGeneralService;

@Service
public class AsistenciaService {

    private final AsistenciaRepository asistenciaRepository;
    private final SesionClaseRepository sesionRepository;
    private final EstudianteRepository estudianteRepository;
    private final UsuarioRepository usuarioRepository;
    private final MatriculaRepository matriculaRepository;
    private final AsignacionSecRepository asignacionSecRepository;
    private final DocenteOftRepository docenteOfertaRepository;
    private final AuditoriaRepository auditoriaRepository;
    private final NotificacionService notificacionService;
    private final AuditoriaGeneralService auditoriaGeneralService;
    

    public AsistenciaService(
        AsistenciaRepository asistenciaRepository,
        SesionClaseRepository sesionRepository,
        EstudianteRepository estudianteRepository,
        UsuarioRepository usuarioRepository,
        MatriculaRepository matriculaRepository,
        AsignacionSecRepository asignacionSecRepository,
        DocenteOftRepository docenteOfertaRepository,
        AuditoriaRepository auditoriaRepository,
        NotificacionService notificacionService,
        AuditoriaGeneralService auditoriaGeneralService

    ) {
        this.asistenciaRepository = asistenciaRepository;
        this.sesionRepository = sesionRepository;
        this.estudianteRepository = estudianteRepository;
        this.usuarioRepository = usuarioRepository;
        this.matriculaRepository = matriculaRepository;
        this.asignacionSecRepository = asignacionSecRepository;
        this.docenteOfertaRepository = docenteOfertaRepository;
        this.auditoriaRepository = auditoriaRepository;
        this.notificacionService = notificacionService;
        this.auditoriaGeneralService = auditoriaGeneralService;
    }

    @Transactional(readOnly = true)
    public List<Asistencia> listar() {
        return asistenciaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Asistencia buscarPorId(Long id, Authentication authentication) {

        Asistencia asistencia = asistenciaRepository.findById(id)
            .orElseThrow(() ->
                new IllegalArgumentException("La asistencia no existe")
            );

        Usuario usuario = obtenerUsuarioAutenticado(authentication);

        validarPermiso(usuario, asistencia.getSesion().getHorario());

        return asistencia;
    }

    @Transactional
    public Asistencia guardar(
        RegistroAsistenciaRequest solicitud,
        Authentication authentication
    ) {

        SesionClase sesion = sesionRepository.findById(solicitud.sesionId())
            .orElseThrow(() ->
                new IllegalArgumentException("La sesión seleccionada no existe")
            );

        if ("CANCELADA".equals(sesion.getEstado())) {
            throw new IllegalArgumentException(
                "No se puede registrar asistencia en una sesión cancelada"
            );
        }

        Estudiante estudiante = estudianteRepository.findById(
            solicitud.estudianteId()
        ).orElseThrow(() ->
            new IllegalArgumentException("El estudiante no existe")
        );

        if (!Boolean.TRUE.equals(estudiante.getActivo())) {
            throw new IllegalArgumentException(
                "No se puede registrar asistencia a un estudiante inactivo"
            );
        }

        HorarioClase horario = sesion.getHorario();

        boolean matriculado = matriculaRepository.tieneMatriculaActiva(
            estudiante.getId(),
            horario.getSeccion().getId(),
            horario.getPeriodo().getId()
        );

        if (!matriculado) {
            throw new IllegalArgumentException(
                "El estudiante no tiene matrícula activa en la sección y período de esta sesión"
            );
        }

        Usuario usuario = obtenerUsuarioAutenticado(authentication);

        validarPermiso(usuario, horario);

        if (asistenciaRepository.existsBySesion_IdAndEstudiante_Id(
            sesion.getId(),
            estudiante.getId()
        )) {
            throw new IllegalArgumentException(
                "Ya existe una asistencia para este estudiante en esta sesión"
            );
        }

        Asistencia asistencia = new Asistencia();

        asistencia.setSesion(sesion);
        asistencia.setEstudiante(estudiante);
        asistencia.setEstado(solicitud.estado());
        asistencia.setObservacion(solicitud.observacion());
        asistencia.setUsuarioRegistra(usuario);

        Asistencia guardada = asistenciaRepository.save(asistencia);

        auditoriaGeneralService.registrar(
            usuario,
            "CREAR",
            "ASISTENCIA",
            guardada.getId().toString(),
            "Se registró la asistencia del estudiante "
                + estudiante.getNombres() + " "
                + estudiante.getApellidos()
                + " con estado " + guardada.getEstado()
        );

        if ("AUSENTE".equals(guardada.getEstado())) {
            notificacionService.registrarAusencia(guardada);
        }

        return guardada;
    }

    @Transactional
    public Asistencia actualizar(
        Long id,
        ActualizarAsistenciaRequest solicitud,
        Authentication authentication
    ) {

        Asistencia asistencia = asistenciaRepository.findById(id)
            .orElseThrow(() ->
                new IllegalArgumentException("La asistencia no existe")
            );

        Usuario usuario = obtenerUsuarioAutenticado(authentication);

        validarPermiso(usuario, asistencia.getSesion().getHorario());

        if ("CANCELADA".equals(asistencia.getSesion().getEstado())) {
            throw new IllegalArgumentException(
                "No se puede modificar la asistencia de una sesión cancelada"
            );
        }

        Auditoria auditoria = new Auditoria();

        auditoria.setAsistencia(asistencia);
        auditoria.setEstadoAnterior(asistencia.getEstado());
        auditoria.setEstadoNuevo(solicitud.estado());
        auditoria.setObservacionAnterior(asistencia.getObservacion());
        auditoria.setObservacionNueva(solicitud.observacion());
        auditoria.setMotivoCambio(solicitud.motivoCambio());
        auditoria.setCambiadoPor(usuario);

        auditoriaRepository.save(auditoria);

        String estadoAnterior = asistencia.getEstado();
        asistencia.setEstado(solicitud.estado());
        asistencia.setObservacion(solicitud.observacion());

        Asistencia actualizada = asistenciaRepository.save(asistencia);

        auditoriaGeneralService.registrar(
            usuario,
            "MODIFICAR",
            "ASISTENCIA",
            actualizada.getId().toString(),
            "Se modificó la asistencia del estudiante "
                + asistencia.getEstudiante().getNombres() + " "
                + asistencia.getEstudiante().getApellidos()
                + ". Estado anterior: " + estadoAnterior
                + ". Estado nuevo: " + actualizada.getEstado()
        );

        if (!"AUSENTE".equals(estadoAnterior)
                && "AUSENTE".equals(actualizada.getEstado())) {

            notificacionService.registrarAusencia(actualizada);
        }

        return actualizada;
    }

    private Usuario obtenerUsuarioAutenticado(
        Authentication authentication
    ) {

        if (authentication == null || authentication.getName() == null) {
            throw new IllegalArgumentException(
                "No se pudo identificar al usuario autenticado"
            );
        }

        Usuario usuario = usuarioRepository.findByCorreo(
            authentication.getName()
        ).orElseThrow(() ->
            new IllegalArgumentException("El usuario autenticado no existe")
        );

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new IllegalArgumentException(
                "El usuario se encuentra inactivo"
            );
        }

        return usuario;
    }

    private void validarPermiso(
        Usuario usuario,
        HorarioClase horario
    ) {

        String rol = usuario.getRol().getNombre();

        if ("DIRECTOR".equals(rol) || "SUBDIRECTOR".equals(rol)) {
            return;
        }

        if (!"DOCENTE".equals(rol)) {
            throw new org.springframework.security.access.AccessDeniedException(
                "No tienes permiso para registrar o modificar asistencias"
            );
        }

        boolean asignado = false;

        if ("SECCION".equals(horario.getTipoSesion())) {

            asignado = asignacionSecRepository.tieneAsignacionActiva(
                usuario.getId(),
                horario.getSeccion().getId(),
                horario.getPeriodo().getId()
            );

        } else if ("ASIGNATURA".equals(horario.getTipoSesion())) {

            if (horario.getOferta() != null) {

                asignado = docenteOfertaRepository.tieneOfertaActiva(
                    usuario.getId(),
                    horario.getOferta().getId()
                );
            }
        }

        if (!asignado) {
            throw new org.springframework.security.access.AccessDeniedException(
                "No tienes asignación para registrar asistencia en esta sesión"
            );
        }
    }

    @Transactional(readOnly = true)
    public List<Asistencia> listarPorSesion(
        Long sesionId,
        Authentication authentication
    ) {

        SesionClase sesion = sesionRepository.findById(sesionId)
            .orElseThrow(() ->
                new IllegalArgumentException("La sesión no existe")
            );

        Usuario usuario = obtenerUsuarioAutenticado(authentication);

        validarPermiso(usuario, sesion.getHorario());

        return asistenciaRepository.findBySesion_Id(sesionId);
    }
}