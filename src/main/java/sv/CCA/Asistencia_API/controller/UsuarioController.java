package sv.CCA.Asistencia_API.controller;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import sv.CCA.Asistencia_API.dto.RegistroUsuarioRequest;
import sv.CCA.Asistencia_API.dto.UsuarioResponse;
import sv.CCA.Asistencia_API.entity.Usuario;
import sv.CCA.Asistencia_API.service.UsuarioService;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public List<UsuarioResponse> listar() {
        return usuarioService.listar().stream().map(this::convertirRespuesta).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponse> buscarPorId(@PathVariable Long id) {
        Usuario usuario = usuarioService.buscarPorId(id);
        if (usuario == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(convertirRespuesta(usuario));
    }

    @PostMapping
    public ResponseEntity<UsuarioResponse> guardar(@Valid @RequestBody RegistroUsuarioRequest solicitud) {
        Usuario usuario = usuarioService.guardar(solicitud);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertirRespuesta(usuario));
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
}
