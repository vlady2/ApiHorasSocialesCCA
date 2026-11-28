package sv.CCA.Asistencia_API.service;

import java.util.List;
import java.util.Locale;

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

    public UsuarioService(UsuarioRepository usuarioRepository,
                          RolRepository rolRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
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
    public Usuario guardar(RegistroUsuarioRequest solicitud) {
        String correo = solicitud.correo().trim().toLowerCase(Locale.ROOT);

        if (usuarioRepository.existsByCorreo(correo)) {
            throw new IllegalArgumentException("El correo ya está registrado.");
        }

        if (solicitud.dui() != null && !solicitud.dui().isBlank()
                && usuarioRepository.existsByDui(solicitud.dui().trim())) {
            throw new IllegalArgumentException("El DUI ya está registrado.");
        }

        Rol rol = rolRepository.findById(solicitud.rolId())
                .orElseThrow(() -> new IllegalArgumentException("El rol seleccionado no existe."));

        Usuario usuario = new Usuario();
        usuario.setRol(rol);
        usuario.setDui(solicitud.dui() == null || solicitud.dui().isBlank() ? null : solicitud.dui().trim());
        usuario.setNombres(solicitud.nombres().trim());
        usuario.setApellidos(solicitud.apellidos().trim());
        usuario.setCorreo(correo);
        usuario.setTelefono(solicitud.telefono());
        usuario.setPasswordHash(passwordEncoder.encode(solicitud.password()));
        usuario.setActivo(true);
        usuario.setDebeCambiarPassword(true);

        return usuarioRepository.save(usuario);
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

        return usuarioRepository.save(usuario);
    }

    @Transactional
    public Usuario desactivar(Long id) {

        Usuario usuario = usuarioRepository.findById(id).orElse(null);

        if (usuario == null) {
            return null;
        }

        usuario.setActivo(false);

        return usuarioRepository.save(usuario);
    }

    @Transactional
    public Usuario activar(Long id) {

        Usuario usuario = usuarioRepository.findById(id).orElse(null);

        if (usuario == null) {
            return null;
        }

        usuario.setActivo(true);

        return usuarioRepository.save(usuario);
    }

}