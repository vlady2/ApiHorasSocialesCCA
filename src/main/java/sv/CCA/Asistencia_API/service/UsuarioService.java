package sv.CCA.Asistencia_API.service;

import java.util.List;
import java.util.Locale;

import org.springframework.security.core.context.SecurityContextHolder;
import sv.CCA.Asistencia_API.dto.CambiarRolRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sv.CCA.Asistencia_API.dto.ActualizarUsuarioRequest;
import sv.CCA.Asistencia_API.dto.RegistroUsuarioRequest;
import sv.CCA.Asistencia_API.entity.Rol;
import sv.CCA.Asistencia_API.entity.Usuario;
import sv.CCA.Asistencia_API.repository.RolRepository;
import sv.CCA.Asistencia_API.repository.UsuarioRepository;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditoriaGeneralService auditoriaGeneralService;

    public UsuarioService(
        UsuarioRepository usuarioRepository,
        RolRepository rolRepository,
        PasswordEncoder passwordEncoder,
        AuditoriaGeneralService auditoriaGeneralService) {

        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditoriaGeneralService = auditoriaGeneralService;
        }

    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return usuarioRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id).orElse(null);
    }

    @Transactional
    public Usuario guardar(
            RegistroUsuarioRequest solicitud,
            Authentication authentication) {

        // Verificar el rol del usuario que realiza el registro
        boolean esDirector = authentication.getAuthorities()
                .stream()
                .anyMatch(autoridad ->
                        autoridad.getAuthority().equals("ROLE_DIRECTOR"));

        boolean esSubdirector = authentication.getAuthorities()
                .stream()
                .anyMatch(autoridad ->
                        autoridad.getAuthority().equals("ROLE_SUBDIRECTOR"));

        // Verificar que tenga permisos para registrar usuarios
        if (!esDirector && !esSubdirector) {
            throw new AccessDeniedException(
                    "No tienes permisos para registrar usuarios.");
        }

        // Verificar que el rol solicitado exista
        Rol rol = rolRepository.findById(solicitud.rolId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "El rol seleccionado no existe."));

        String nombreRol = rol.getNombre()
                .trim().toUpperCase(Locale.ROOT);

        // Verificar que el rol solicitado sea válido
        if (!nombreRol.equals("DIRECTOR")
                && !nombreRol.equals("SUBDIRECTOR")
                && !nombreRol.equals("DOCENTE")
                && !nombreRol.equals("SECRETARIA")) {

            throw new IllegalArgumentException(
                    "El rol seleccionado no está permitido.");
        }

        // El subdirector no puede crear directores
        if (esSubdirector && nombreRol.equals("DIRECTOR")) {
            throw new AccessDeniedException(
                    "El subdirector no tiene permisos para crear directores.");
        }

        // Normalizar correo
        String correo = solicitud.correo()
                .trim().toLowerCase(Locale.ROOT);

        // Verificar correo duplicado
        if (usuarioRepository.existsByCorreo(correo)) {
            throw new IllegalArgumentException(
                    "El correo ya está registrado.");
        }

        // Verificar DUI duplicado
        if (solicitud.dui() != null && !solicitud.dui().isBlank()
                && usuarioRepository.existsByDui(solicitud.dui().trim())) {

            throw new IllegalArgumentException(
                    "El DUI ya está registrado.");
        }

        // Crear usuario
        Usuario usuario = new Usuario();

        usuario.setRol(rol);

        usuario.setDui(
                solicitud.dui() == null || solicitud.dui().isBlank()
                        ? null
                        : solicitud.dui().trim()
        );

        usuario.setNombres(solicitud.nombres().trim());
        usuario.setApellidos(solicitud.apellidos().trim());
        usuario.setCorreo(correo);
        usuario.setTelefono(solicitud.telefono());

        usuario.setPasswordHash(
                passwordEncoder.encode(solicitud.password())
        );

        usuario.setActivo(true);
        usuario.setDebeCambiarPassword(true);

        Usuario guardado = usuarioRepository.save(usuario);

        auditoriaGeneralService.registrar(
                authentication,
                "CREAR",
                "USUARIO",
                guardado.getId().toString(),
                "Se creó el usuario "
                        + guardado.getNombres() + " "
                        + guardado.getApellidos()
                        + " con el rol " + nombreRol
        );

        return guardado;
    }

    @Transactional
    public Usuario actualizar(Long id, ActualizarUsuarioRequest solicitud) {

        Usuario usuario = usuarioRepository.findById(id).orElse(null);

        if (usuario == null) {
            return null;
        }

        String correo = solicitud.correo().trim().toLowerCase(Locale.ROOT);

        if (usuarioRepository.existsByCorreoAndIdNot(correo, id)) {
            throw new IllegalArgumentException("El correo ya está registrado por otro usuario.");
        }

        String dui = solicitud.dui() == null || solicitud.dui().isBlank()
                ? null
                : solicitud.dui().trim();

        if (dui != null && usuarioRepository.existsByDuiAndIdNot(dui, id)) {
            throw new IllegalArgumentException("El DUI ya está registrado por otro usuario.");
        }

        usuario.setNombres(solicitud.nombres().trim());
        usuario.setApellidos(solicitud.apellidos().trim());
        usuario.setDui(dui);
        usuario.setCorreo(correo);
        usuario.setTelefono(
                solicitud.telefono() == null || solicitud.telefono().isBlank()
                        ? null
                        : solicitud.telefono().trim()
        );

        Usuario actualizado = usuarioRepository.save(usuario);

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        auditoriaGeneralService.registrar(
                authentication,
                "MODIFICAR",
                "USUARIO",
                actualizado.getId().toString(),
                "Se actualizaron los datos personales del usuario "
                        + actualizado.getNombres() + " "
                        + actualizado.getApellidos()
        );

        return actualizado;
    }

    @Transactional
    public Usuario cambiarRol(
            Long id,
            CambiarRolRequest solicitud,
            Authentication authentication) {

        // Obtener el usuario que se desea modificar
        Usuario usuario = usuarioRepository.findById(id)
                .orElse(null);

        if (usuario == null) {
            return null;
        }

        // Obtener el ID del usuario autenticado
        String correo = authentication.getName();

        Usuario usuarioAutenticado = usuarioRepository
                .findByCorreo(correo)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el usuario autenticado."));

        // Evitar que alguien cambie su propio rol
        if (usuarioAutenticado.getId().equals(id)) {
            throw new AccessDeniedException(
                    "No puedes modificar tu propio rol.");
        }

        // Verificar los permisos del usuario autenticado
        boolean esDirector = authentication.getAuthorities()
                .stream()
                .anyMatch(autoridad ->
                        autoridad.getAuthority().equals("ROLE_DIRECTOR"));

        boolean esSubdirector = authentication.getAuthorities()
                .stream()
                .anyMatch(autoridad ->
                        autoridad.getAuthority().equals("ROLE_SUBDIRECTOR"));

        if (!esDirector && !esSubdirector) {
            throw new AccessDeniedException(
                    "No tienes permisos para cambiar roles.");
        }

        // Buscar el nuevo rol
        Rol nuevoRol = rolRepository.findById(solicitud.rolId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "El rol seleccionado no existe."));

        String nombreRol = nuevoRol.getNombre()
                .trim().toUpperCase(Locale.ROOT);

        // Verificar que sea uno de los roles permitidos
        if (!nombreRol.equals("DIRECTOR")
                && !nombreRol.equals("SUBDIRECTOR")
                && !nombreRol.equals("DOCENTE")
                && !nombreRol.equals("SECRETARIA")) {

            throw new IllegalArgumentException(
                    "El rol seleccionado no está permitido.");
        }

        // El subdirector no puede asignar el rol DIRECTOR
        if (esSubdirector && nombreRol.equals("DIRECTOR")) {
            throw new AccessDeniedException(
                    "El subdirector no puede asignar el rol DIRECTOR.");
        }

        // Guardar el rol anterior
        String rolAnterior = usuario.getRol().getNombre();

        // Actualizar el rol
        usuario.setRol(nuevoRol);

        Usuario actualizado = usuarioRepository.save(usuario);

        auditoriaGeneralService.registrar(
                authentication,
                "CAMBIAR_ROL",
                "USUARIO",
                actualizado.getId().toString(),
                "Se cambió el rol del usuario "
                        + actualizado.getNombres() + " "
                        + actualizado.getApellidos()
                        + ". Rol anterior: " + rolAnterior
                        + ". Rol nuevo: " + nombreRol
        );

        return actualizado;
    }

    @Transactional
    public Usuario desactivar(Long id) {

        Usuario usuario = usuarioRepository.findById(id).orElse(null);

        if (usuario == null) {
            return null;
        }

        if (usuario.getActivo()) {

        usuario.setActivo(false);

        Usuario actualizado = usuarioRepository.save(usuario);

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        auditoriaGeneralService.registrar(
                authentication,
                "DESACTIVAR",
                "USUARIO",
                actualizado.getId().toString(),
                "Se desactivó el usuario "
                        + actualizado.getNombres() + " "
                        + actualizado.getApellidos()
        );

        return actualizado;
        }

        return usuario;
    }

    @Transactional
    public Usuario activar(Long id) {

        Usuario usuario = usuarioRepository.findById(id).orElse(null);

        if (usuario == null) {
            return null;
        }

        if (!usuario.getActivo()) {

        usuario.setActivo(true);

        Usuario actualizado = usuarioRepository.save(usuario);

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        auditoriaGeneralService.registrar(
                authentication,
                "ACTIVAR",
                "USUARIO",
                actualizado.getId().toString(),
                "Se activó el usuario "
                        + actualizado.getNombres() + " "
                        + actualizado.getApellidos()
        );

        return actualizado;
        }

        return usuario;
    }
}