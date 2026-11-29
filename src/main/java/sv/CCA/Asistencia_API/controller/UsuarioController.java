package sv.CCA.Asistencia_API.controller;

import java.util.List;

import sv.CCA.Asistencia_API.dto.CambiarRolRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import sv.CCA.Asistencia_API.repository.UsuarioRepository;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.security.access.prepost.PreAuthorize;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PutMapping;
import sv.CCA.Asistencia_API.dto.ActualizarUsuarioRequest;
import sv.CCA.Asistencia_API.dto.RegistroUsuarioRequest;
import sv.CCA.Asistencia_API.dto.UsuarioResponse;
import sv.CCA.Asistencia_API.entity.Usuario;
import sv.CCA.Asistencia_API.service.UsuarioService;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final UsuarioRepository usuarioRepository;

    public UsuarioController(UsuarioService usuarioService,
        UsuarioRepository usuarioRepository
    ) {
        this.usuarioService = usuarioService;
        this.usuarioRepository = usuarioRepository;
    }
    
    @PreAuthorize("hasAnyRole('DIRECTOR', 'SUBDIRECTOR')")
    @GetMapping
    public List<UsuarioResponse> listar() {
        return usuarioService.listar().stream().map(this::convertirRespuesta).toList();
    }

    @PreAuthorize("hasAnyRole('DIRECTOR', 'SUBDIRECTOR')")
    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponse> buscarPorId(@PathVariable Long id) {
        Usuario usuario = usuarioService.buscarPorId(id);
        if (usuario == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(convertirRespuesta(usuario));
    }

    @PreAuthorize("hasAnyRole('DIRECTOR', 'SUBDIRECTOR')")
    @PostMapping
    public ResponseEntity<UsuarioResponse> guardar(
            @Valid @RequestBody RegistroUsuarioRequest solicitud,
            Authentication authentication) {

        Usuario usuario = usuarioService.guardar(solicitud, authentication);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(convertirRespuesta(usuario));
    }

    private UsuarioResponse convertirRespuesta(Usuario usuario) {
        return new UsuarioResponse(
            usuario.getId(),
            usuario.getRol().getId(),
            usuario.getRol().getNombre(),
            usuario.getDui(),
            usuario.getNombres(),
            usuario.getApellidos(),
            usuario.getNombres() + " " + usuario.getApellidos(),
            usuario.getCorreo(),
            usuario.getTelefono(),
            Boolean.TRUE.equals(usuario.getActivo()),
            Boolean.TRUE.equals(usuario.getDebeCambiarPassword())
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<UsuarioResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ActualizarUsuarioRequest solicitud,
            Authentication authentication) {

        // Obtener el correo del usuario autenticado
        String correoUsuario = authentication.getName();

        // Verificar si el usuario que inició sesión existe
        Usuario usuarioAutenticado = usuarioRepository
                .findByCorreo(correoUsuario)
                .orElseThrow(() -> new RuntimeException(
                        "No se encontró el usuario autenticado."));

        // Verificar si está modificando su propia información
        boolean esPropietario =
                usuarioAutenticado.getId().equals(id);

        // Verificar si tiene permisos administrativos
        boolean esAdministrador = authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(rol ->
                        rol.equals("ROLE_DIRECTOR")
                        || rol.equals("ROLE_SUBDIRECTOR"));

        // Si no es propietario ni administrador, denegar
        if (!esPropietario && !esAdministrador) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "No tienes permisos para modificar los datos de este usuario.");
        }

        Usuario usuario = usuarioService.actualizar(id, solicitud);

        if (usuario == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertirRespuesta(usuario));
    }

    @PreAuthorize("hasAnyRole('DIRECTOR', 'SUBDIRECTOR')")
    @PatchMapping("/{id}/rol")
    public ResponseEntity<UsuarioResponse> cambiarRol(
            @PathVariable Long id,
            @Valid @RequestBody CambiarRolRequest solicitud,
            Authentication authentication) {

        Usuario usuario = usuarioService.cambiarRol(
                id, solicitud, authentication);

        if (usuario == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertirRespuesta(usuario));
    }

    @PreAuthorize("hasAnyRole('DIRECTOR', 'SUBDIRECTOR')")
    @PatchMapping("/{id}/desactivar")
    public ResponseEntity<UsuarioResponse> desactivar(@PathVariable Long id) {

        Usuario usuario = usuarioService.desactivar(id);

        if (usuario == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertirRespuesta(usuario));
    }

    @PreAuthorize("hasAnyRole('DIRECTOR', 'SUBDIRECTOR')")
    @PatchMapping("/{id}/activar")
    public ResponseEntity<UsuarioResponse> activar(@PathVariable Long id) {

        Usuario usuario = usuarioService.activar(id);

        if (usuario == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertirRespuesta(usuario));
    }

}
