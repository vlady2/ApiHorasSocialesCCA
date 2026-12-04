package sv.CCA.Asistencia_API.service;

import sv.CCA.Asistencia_API.service.AuditoriaGeneralService;
import java.time.LocalDateTime;
import java.util.List;
import sv.CCA.Asistencia_API.entity.Justificacion;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;

import sv.CCA.Asistencia_API.dto.RegistrarJustificacionRequest;
import sv.CCA.Asistencia_API.dto.ResolverJustificacionRequest;
import sv.CCA.Asistencia_API.entity.Asistencia;
import sv.CCA.Asistencia_API.entity.Auditoria;
import sv.CCA.Asistencia_API.entity.Estudiante;
import sv.CCA.Asistencia_API.entity.Justificacion;
import sv.CCA.Asistencia_API.entity.Usuario;
import sv.CCA.Asistencia_API.repository.AsistenciaRepository;
import sv.CCA.Asistencia_API.repository.AuditoriaRepository;
import sv.CCA.Asistencia_API.repository.EstudianteRepository;
import sv.CCA.Asistencia_API.repository.JustificacionRepository;
import sv.CCA.Asistencia_API.repository.UsuarioRepository;

@Service
public class JustificacionService {

    private final JustificacionRepository justificacionRepository;
    private final AsistenciaRepository asistenciaRepository;
    private final EstudianteRepository estudianteRepository;
    private final UsuarioRepository usuarioRepository;
    private final AuditoriaRepository auditoriaRepository;
    private final NotificacionService notificacionService;
    private final AuditoriaGeneralService auditoriaGeneralService;

    public JustificacionService(
        JustificacionRepository justificacionRepository,
        AsistenciaRepository asistenciaRepository,
        EstudianteRepository estudianteRepository,
        UsuarioRepository usuarioRepository,
        AuditoriaRepository auditoriaRepository,
        NotificacionService notificacionService,
        AuditoriaGeneralService auditoriaGeneralService
    ) {
        this.justificacionRepository = justificacionRepository;
        this.asistenciaRepository = asistenciaRepository;
        this.estudianteRepository = estudianteRepository;
        this.usuarioRepository = usuarioRepository;
        this.auditoriaRepository = auditoriaRepository;
        this.notificacionService = notificacionService;
        this.auditoriaGeneralService = auditoriaGeneralService;
    }

    // Registrar una justificación en nombre del estudiante
    @Transactional
    public Justificacion registrar(
        RegistrarJustificacionRequest solicitud,
        Authentication authentication
    ) {

        Usuario usuario = obtenerUsuarioAutenticado(authentication);

        validarRolSecretaria(usuario);

        Asistencia asistencia = asistenciaRepository.findById(
            solicitud.asistenciaId()
        ).orElseThrow(() ->
            new IllegalArgumentException("La asistencia no existe")
        );

        Estudiante estudiante = estudianteRepository.findById(
            solicitud.solicitadoPorEstudianteId()
        ).orElseThrow(() ->
            new IllegalArgumentException("El estudiante no existe")
        );

        // Comprobar que la asistencia pertenece al estudiante indicado
        if (!asistencia.getEstudiante().getId().equals(estudiante.getId())) {
            throw new IllegalArgumentException(
                "La asistencia seleccionada no pertenece al estudiante indicado"
            );
        }

        // Solo se pueden justificar asistencias AUSENTES
        if (!"AUSENTE".equals(asistencia.getEstado())) {
            throw new IllegalArgumentException(
                "Solo se pueden justificar asistencias con estado AUSENTE"
            );
        }

        // Evitar dos justificaciones pendientes para la misma asistencia
        if (justificacionRepository.existsByAsistencia_IdAndEstado(
            asistencia.getId(),
            "PENDIENTE"
        )) {
            throw new IllegalArgumentException(
                "Esta asistencia ya tiene una justificación pendiente"
            );
        }

        Justificacion justificacion =
            new Justificacion();

            justificacion.setAsistencia(asistencia);
            justificacion.setEstudiante(estudiante);
            justificacion.setRegistradoPor(usuario);
            justificacion.setDescripcion(solicitud.descripcion());
            justificacion.setDocumentoUrl(solicitud.documentoUrl());
            justificacion.setEstado("PENDIENTE");

            Justificacion guardada = justificacionRepository.saveAndFlush(justificacion);

            auditoriaGeneralService.registrar(
            authentication,
            "CREAR",
            "JUSTIFICACION",
            guardada.getId().toString(),
            "Se registró una justificación para el estudiante "
                + estudiante.getNombres() + " " + estudiante.getApellidos()
        );
        // Generar notificación de justificación registrada
        notificacionService.registrarJustificacion(
            guardada,
            "JUSTIFICACION_REGISTRADA"
        );

        return justificacionRepository.findById(guardada.getId())
            .orElse(guardada);
    }

    // Consultar todas las justificaciones
    @Transactional(readOnly = true)
    public List<Justificacion> listarTodas(
        Authentication authentication
    ) {

        Usuario usuario = obtenerUsuarioAutenticado(authentication);

        validarRolAdministrador(usuario);

        return justificacionRepository.findAllByOrderByFechaSolicitudDesc();
    }

    // Consultar las gestiones registradas por SECRETARIA
    @Transactional(readOnly = true)
    public List<Justificacion> listarMisGestiones(
        Authentication authentication
    ) {

        Usuario usuario = obtenerUsuarioAutenticado(authentication);

        validarRolSecretaria(usuario);

        return justificacionRepository
            .findByRegistradoPor_IdOrderByFechaSolicitudDesc(usuario.getId());
    }

    // Consultar una justificación específica
    @Transactional(readOnly = true)
    public Justificacion buscarPorId(
        Long id,
        Authentication authentication
    ) {

        Usuario usuario = obtenerUsuarioAutenticado(authentication);

        Justificacion justificacion =
            justificacionRepository.findById(id)
                .orElseThrow(() ->
                    new IllegalArgumentException(
                        "La justificación no existe"
                    )
                );

        String rol = usuario.getRol().getNombre();

        if ("DIRECTOR".equals(rol) || "SUBDIRECTOR".equals(rol)) {
            return justificacion;
        }

        if ("SECRETARIA".equals(rol)
            && justificacion.getRegistradoPor().getId().equals(usuario.getId())) {
            return justificacion;
        }

        throw new AccessDeniedException(
            "No tienes permiso para consultar esta justificación"
        );
    }

    // Aprobar una justificación
    @Transactional
    public Justificacion aprobar(
        Long id,
        ResolverJustificacionRequest solicitud,
        Authentication authentication
    ) {

        Usuario usuario = obtenerUsuarioAutenticado(authentication);

        validarRolAdministrador(usuario);

        Justificacion justificacion =
            obtenerJustificacionPendiente(id);

        Asistencia asistencia = justificacion.getAsistencia();

        // La asistencia debe continuar AUSENTE al momento de aprobar
        if (!"AUSENTE".equals(asistencia.getEstado())) {
            throw new IllegalArgumentException(
                "La asistencia ya no tiene estado AUSENTE y no puede justificarse"
            );
        }

        // Registrar el cambio en la auditoría de asistencias
        Auditoria auditoria = new Auditoria();

        auditoria.setAsistencia(asistencia);
        auditoria.setEstadoAnterior(asistencia.getEstado());
        auditoria.setEstadoNuevo("JUSTIFICADA");
        auditoria.setObservacionAnterior(asistencia.getObservacion());
        auditoria.setObservacionNueva(asistencia.getObservacion());
        auditoria.setMotivoCambio(
            construirMotivo("Justificación aprobada", solicitud.observacionRevision())
        );
        auditoria.setCambiadoPor(usuario);

        auditoriaRepository.save(auditoria);

        // Cambiar automáticamente la asistencia
        asistencia.setEstado("JUSTIFICADA");
        asistenciaRepository.save(asistencia);

        // Resolver la justificación
        justificacion.setEstado("APROBADA");
        justificacion.setRevisadoPor(usuario);
        justificacion.setFechaRevision(LocalDateTime.now());
        justificacion.setObservacionRevision(
            solicitud.observacionRevision()
        );

        Justificacion guardada = justificacionRepository.saveAndFlush(justificacion);

        auditoriaGeneralService.registrar(
            authentication,
            "APROBAR",
            "JUSTIFICACION",
            guardada.getId().toString(),
            "Se aprobó la justificación del estudiante "
                + justificacion.getEstudiante().getNombres() + " "
                + justificacion.getEstudiante().getApellidos()
        );
        // Generar notificación de justificación aprobada
        notificacionService.registrarJustificacion(
            guardada,
            "JUSTIFICACION_APROBADA"
        );

        return justificacionRepository.findById(guardada.getId())
            .orElse(guardada);
    }

    // Rechazar una justificación
    @Transactional
    public Justificacion rechazar(
        Long id,
        ResolverJustificacionRequest solicitud,
        Authentication authentication
    ) {

        Usuario usuario = obtenerUsuarioAutenticado(authentication);

        validarRolAdministrador(usuario);

        Justificacion justificacion =
            obtenerJustificacionPendiente(id);

        justificacion.setEstado("RECHAZADA");
        justificacion.setRevisadoPor(usuario);
        justificacion.setFechaRevision(LocalDateTime.now());
        justificacion.setObservacionRevision(
            solicitud.observacionRevision()
        );

        Justificacion guardada = justificacionRepository.saveAndFlush(justificacion);
        auditoriaGeneralService.registrar(
            authentication,
            "RECHAZAR",
            "JUSTIFICACION",
            guardada.getId().toString(),
            "Se rechazó la justificación del estudiante "
                + justificacion.getEstudiante().getNombres() + " "
                + justificacion.getEstudiante().getApellidos()
        );

        // Generar notificación de justificación rechazada
        notificacionService.registrarJustificacion(
            guardada,
            "JUSTIFICACION_RECHAZADA"
        );

        return justificacionRepository.findById(guardada.getId())
            .orElse(guardada);
    }

    private Justificacion obtenerJustificacionPendiente(Long id) {

        Justificacion justificacion =
            justificacionRepository.findById(id)
                .orElseThrow(() ->
                    new IllegalArgumentException(
                        "La justificación no existe"
                    )
                );

        if (!"PENDIENTE".equals(justificacion.getEstado())) {
            throw new IllegalArgumentException(
                "Esta justificación ya fue resuelta y no puede modificarse"
            );
        }

        return justificacion;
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
            new IllegalArgumentException(
                "El usuario autenticado no existe"
            )
        );

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new IllegalArgumentException(
                "El usuario se encuentra inactivo"
            );
        }

        return usuario;
    }

    private void validarRolSecretaria(Usuario usuario) {

        if (!"SECRETARIA".equals(usuario.getRol().getNombre())) {
            throw new AccessDeniedException(
                "Solo SECRETARIA puede realizar esta acción"
            );
        }
    }

    private void validarRolAdministrador(Usuario usuario) {

        String rol = usuario.getRol().getNombre();

        if (!"DIRECTOR".equals(rol) && !"SUBDIRECTOR".equals(rol)) {
            throw new AccessDeniedException(
                "Solo DIRECTOR o SUBDIRECTOR pueden realizar esta acción"
            );
        }
    }

    private String construirMotivo(String titulo, String observacion) {

        String motivo = titulo;

        if (observacion != null && !observacion.isBlank()) {
            motivo += ": " + observacion.trim();
        }

        if (motivo.length() > 500) {
            motivo = motivo.substring(0, 500);
        }

        return motivo;
    }
}