package sv.CCA.Asistencia_API.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;

import sv.CCA.Asistencia_API.dto.RegistrarIncidenciaRequest;
import sv.CCA.Asistencia_API.dto.ActualizarDescripcionIncidenciaRequest;
import sv.CCA.Asistencia_API.dto.CambiarEstadoIncidenciaRequest;

import sv.CCA.Asistencia_API.entity.Estudiante;
import sv.CCA.Asistencia_API.entity.HorarioClase;
import sv.CCA.Asistencia_API.entity.Incidencia;
import sv.CCA.Asistencia_API.entity.SesionClase;
import sv.CCA.Asistencia_API.entity.TipoIncidencia;
import sv.CCA.Asistencia_API.entity.Usuario;

import sv.CCA.Asistencia_API.repository.AsignacionSecRepository;
import sv.CCA.Asistencia_API.repository.DocenteOftRepository;
import sv.CCA.Asistencia_API.repository.EstudianteRepository;
import sv.CCA.Asistencia_API.repository.IncidenciaRepository;
import sv.CCA.Asistencia_API.repository.MatriculaRepository;
import sv.CCA.Asistencia_API.repository.SesionClaseRepository;
import sv.CCA.Asistencia_API.repository.TipoIncidenciaRepository;
import sv.CCA.Asistencia_API.repository.UsuarioRepository;

@Service
public class IncidenciaService {

    private final IncidenciaRepository incidenciaRepository;
    private final EstudianteRepository estudianteRepository;
    private final TipoIncidenciaRepository tipoIncidenciaRepository;
    private final SesionClaseRepository sesionRepository;
    private final UsuarioRepository usuarioRepository;
    private final MatriculaRepository matriculaRepository;
    private final AsignacionSecRepository asignacionSecRepository;
    private final DocenteOftRepository docenteOftRepository;
    private final NotificacionService notificacionService;
    private final AuditoriaGeneralService auditoriaGeneralService;

    public IncidenciaService(
        IncidenciaRepository incidenciaRepository,
        EstudianteRepository estudianteRepository,
        TipoIncidenciaRepository tipoIncidenciaRepository,
        SesionClaseRepository sesionRepository,
        UsuarioRepository usuarioRepository,
        MatriculaRepository matriculaRepository,
        AsignacionSecRepository asignacionSecRepository,
        DocenteOftRepository docenteOftRepository,
        NotificacionService notificacionService,
        AuditoriaGeneralService auditoriaGeneralService
    ) {
        this.incidenciaRepository = incidenciaRepository;
        this.estudianteRepository = estudianteRepository;
        this.tipoIncidenciaRepository = tipoIncidenciaRepository;
        this.sesionRepository = sesionRepository;
        this.usuarioRepository = usuarioRepository;
        this.matriculaRepository = matriculaRepository;
        this.asignacionSecRepository = asignacionSecRepository;
        this.docenteOftRepository = docenteOftRepository;
        this.notificacionService = notificacionService;
        this.auditoriaGeneralService = auditoriaGeneralService;
    }

    // Registrar una incidencia
    @Transactional
    public Incidencia registrar(
        RegistrarIncidenciaRequest solicitud,
        Authentication authentication
    ) {

        Usuario usuario = obtenerUsuarioAutenticado(authentication);

        validarPermisoRegistrar(usuario);

        Estudiante estudiante = estudianteRepository.findById(
            solicitud.estudianteId()
        ).orElseThrow(() ->
            new IllegalArgumentException("El estudiante no existe")
        );

        if (!Boolean.TRUE.equals(estudiante.getActivo())) {
            throw new IllegalArgumentException(
                "No se puede registrar una incidencia para un estudiante inactivo"
            );
        }

        TipoIncidencia tipo = tipoIncidenciaRepository.findById(
            solicitud.tipoIncidenciaId()
        ).orElseThrow(() ->
            new IllegalArgumentException("El tipo de incidencia no existe")
        );

        SesionClase sesion = null;

        if (solicitud.sesionId() != null) {

            sesion = sesionRepository.findById(solicitud.sesionId())
                .orElseThrow(() ->
                    new IllegalArgumentException("La sesión no existe")
                );

            if ("CANCELADA".equals(sesion.getEstado())) {
                throw new IllegalArgumentException(
                    "No se puede registrar una incidencia en una sesión cancelada"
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

            validarPermisoSobreSesion(usuario, horario);

        } else if ("DOCENTE".equals(usuario.getRol().getNombre())) {

            throw new IllegalArgumentException(
                "DOCENTE debe relacionar la incidencia con una sesión de clase"
            );
        }

        Incidencia incidencia = new Incidencia();

        incidencia.setEstudiante(estudiante);
        incidencia.setTipoIncidencia(tipo);
        incidencia.setSesion(sesion);
        incidencia.setRegistradoPor(usuario);
        incidencia.setDescripcion(solicitud.descripcion().trim());
        incidencia.setEstado("REGISTRADA");

        Incidencia guardada = incidenciaRepository.save(incidencia);

        auditoriaGeneralService.registrar(
            authentication,
            "CREAR",
            "INCIDENCIA",
            guardada.getId().toString(),
            "Se registró una incidencia para el estudiante "
                + estudiante.getNombres() + " "
                + estudiante.getApellidos()
        );
        // Generar notificación automática para el responsable
        notificacionService.registrarIncidencia(guardada);

        return guardada;
    }

    // Consultar incidencias según el rol
    @Transactional(readOnly = true)
    public List<Incidencia> listar(Authentication authentication) {

        Usuario usuario = obtenerUsuarioAutenticado(authentication);

        String rol = usuario.getRol().getNombre();

        if ("DIRECTOR".equals(rol)
            || "SUBDIRECTOR".equals(rol)
            || "SECRETARIA".equals(rol)) {

            return incidenciaRepository.findAllByOrderByFechaIncidenciaDesc();
        }

        if (!"DOCENTE".equals(rol)) {
            throw new AccessDeniedException(
                "No tienes permiso para consultar incidencias"
            );
        }

        return incidenciaRepository.findAllByOrderByFechaIncidenciaDesc()
            .stream()
            .filter(incidencia ->
                incidencia.getSesion() != null
                && tieneAsignacionSobreHorario(
                    usuario,
                    incidencia.getSesion().getHorario()
                )
            )
            .toList();
    }

    // Consultar una incidencia por ID
    @Transactional(readOnly = true)
    public Incidencia buscarPorId(
        Long id,
        Authentication authentication
    ) {

        Usuario usuario = obtenerUsuarioAutenticado(authentication);

        Incidencia incidencia = incidenciaRepository.findById(id)
            .orElseThrow(() ->
                new IllegalArgumentException("La incidencia no existe")
            );

        validarPermisoConsultar(usuario, incidencia);

        return incidencia;
    }

    // Modificar la descripción de una incidencia
    @Transactional
    public Incidencia actualizarDescripcion(
        Long id,
        ActualizarDescripcionIncidenciaRequest solicitud,
        Authentication authentication
    ) {

        Usuario usuario = obtenerUsuarioAutenticado(authentication);

        validarPermisoAdministrador(usuario);

        Incidencia incidencia = buscarIncidencia(id);

        if ("CERRADA".equals(incidencia.getEstado())) {
            throw new IllegalArgumentException(
                "No se puede modificar la descripción de una incidencia cerrada"
            );
        }

        incidencia.setDescripcion(solicitud.descripcion().trim());

        Incidencia guardada = incidenciaRepository.save(incidencia);

        auditoriaGeneralService.registrar(
            authentication,
            "MODIFICAR",
            "INCIDENCIA",
            guardada.getId().toString(),
            "Se modificó la descripción de la incidencia"
        );

        return guardada;
    }

    // Cambiar el estado de una incidencia
    @Transactional
    public Incidencia cambiarEstado(
        Long id,
        CambiarEstadoIncidenciaRequest solicitud,
        Authentication authentication
    ) {

        Usuario usuario = obtenerUsuarioAutenticado(authentication);

        validarPermisoAdministrador(usuario);

        Incidencia incidencia = buscarIncidencia(id);

        String estadoActual = incidencia.getEstado();
        String estadoNuevo = solicitud.estado();

        validarTransicionEstado(estadoActual, estadoNuevo);

        incidencia.setEstado(estadoNuevo);

        Incidencia guardada = incidenciaRepository.save(incidencia);

        auditoriaGeneralService.registrar(
            authentication,
            "CAMBIAR_ESTADO",
            "INCIDENCIA",
            guardada.getId().toString(),
            "Se cambió el estado de la incidencia de "
                + estadoActual + " a " + estadoNuevo
        );

        return guardada;
    }

    private void validarTransicionEstado(
        String estadoActual,
        String estadoNuevo
    ) {

        boolean transicionValida =
            ("REGISTRADA".equals(estadoActual)
                && "EN_REVISION".equals(estadoNuevo))
            ||
            ("EN_REVISION".equals(estadoActual)
                && "ATENDIDA".equals(estadoNuevo))
            ||
            ("ATENDIDA".equals(estadoActual)
                && "CERRADA".equals(estadoNuevo));

        if (!transicionValida) {
            throw new IllegalArgumentException(
                "No se permite cambiar el estado de "
                + estadoActual + " a " + estadoNuevo
                + ". Debe seguirse el orden REGISTRADA, EN_REVISION, ATENDIDA y CERRADA"
            );
        }
    }

    private Incidencia buscarIncidencia(Long id) {

        return incidenciaRepository.findById(id)
            .orElseThrow(() ->
                new IllegalArgumentException("La incidencia no existe")
            );
    }

    private void validarPermisoRegistrar(Usuario usuario) {

        String rol = usuario.getRol().getNombre();

        if (!"DIRECTOR".equals(rol)
            && !"SUBDIRECTOR".equals(rol)
            && !"DOCENTE".equals(rol)) {

            throw new AccessDeniedException(
                "No tienes permiso para registrar incidencias"
            );
        }
    }

    private void validarPermisoAdministrador(Usuario usuario) {

        String rol = usuario.getRol().getNombre();

        if (!"DIRECTOR".equals(rol) && !"SUBDIRECTOR".equals(rol)) {
            throw new AccessDeniedException(
                "Solo DIRECTOR o SUBDIRECTOR pueden realizar esta acción"
            );
        }
    }

    private void validarPermisoConsultar(
        Usuario usuario,
        Incidencia incidencia
    ) {

        String rol = usuario.getRol().getNombre();

        if ("DIRECTOR".equals(rol)
            || "SUBDIRECTOR".equals(rol)
            || "SECRETARIA".equals(rol)) {
            return;
        }

        if ("DOCENTE".equals(rol)
            && incidencia.getSesion() != null
            && tieneAsignacionSobreHorario(
                usuario,
                incidencia.getSesion().getHorario()
            )) {
            return;
        }

        throw new AccessDeniedException(
            "No tienes permiso para consultar esta incidencia"
        );
    }

    private void validarPermisoSobreSesion(
        Usuario usuario,
        HorarioClase horario
    ) {

        String rol = usuario.getRol().getNombre();

        if ("DIRECTOR".equals(rol) || "SUBDIRECTOR".equals(rol)) {
            return;
        }

        if ("DOCENTE".equals(rol)
            && tieneAsignacionSobreHorario(usuario, horario)) {
            return;
        }

        throw new AccessDeniedException(
            "No tienes asignación para registrar incidencias en esta sesión"
        );
    }

    private boolean tieneAsignacionSobreHorario(
        Usuario usuario,
        HorarioClase horario
    ) {

        if (!"DOCENTE".equals(usuario.getRol().getNombre())) {
            return false;
        }

        if ("SECCION".equals(horario.getTipoSesion())) {

            return asignacionSecRepository.tieneAsignacionActiva(
                usuario.getId(),
                horario.getSeccion().getId(),
                horario.getPeriodo().getId()
            );

        } else if ("ASIGNATURA".equals(horario.getTipoSesion())) {

            if (horario.getOferta() != null) {

                return docenteOftRepository.tieneOfertaActiva(
                    usuario.getId(),
                    horario.getOferta().getId()
                );
            }
        }

        return false;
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
}