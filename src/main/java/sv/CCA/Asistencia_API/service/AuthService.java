package sv.CCA.Asistencia_API.service;

import java.util.Locale;

import org.springframework.transaction.annotation.Transactional;
import sv.CCA.Asistencia_API.dto.CambiarPasswordRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import sv.CCA.Asistencia_API.dto.LoginRequest;
import sv.CCA.Asistencia_API.dto.LoginResponse;
import sv.CCA.Asistencia_API.entity.Usuario;
import sv.CCA.Asistencia_API.repository.UsuarioRepository;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest request) {

        // Buscar usuario por correo
        Usuario usuario = usuarioRepository
            .findByCorreo(request.correo().trim().toLowerCase())
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Credenciales incorrectas"
                )
            );

        System.out.println("LOGIN: Usuario encontrado");

        System.out.println("LOGIN: Estado activo = " + usuario.getActivo());

        System.out.println("LOGIN: Correo = " + usuario.getCorreo());

        // Comprobar si el usuario está activo
        if (!usuario.getActivo()) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "El usuario está inactivo"
            );
        }

        System.out.println("LOGIN: Verificando contraseña");
        // Comprobar contraseña
        if (!passwordEncoder.matches(
                request.password(),
                usuario.getPasswordHash())) {

            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Credenciales incorrectas"
            );
        }
        System.out.println("LOGIN: Contraseña correcta");
        // Obtener información del rol
        Long rolId = usuario.getRol().getId();

        String rolNombre = usuario.getRol()
            .getNombre()
            .trim()
            .toUpperCase(Locale.ROOT);

        System.out.println("LOGIN: Obteniendo rol");
        // Generar token con el rol del usuario
        String token = jwtService.generarToken(
            usuario.getCorreo(),
            rolId,
            rolNombre
        );
        System.out.println("LOGIN: Token generado correctamente");
        // Devolver información del usuario
        return new LoginResponse(
            token,
            "Bearer",
            jwtService.obtenerExpiracion(),
            usuario.getId(),
            usuario.getNombres(),
            usuario.getApellidos(),
            usuario.getCorreo(),
            rolId,
            usuario.getDebeCambiarPassword()
        );
    }

    @Transactional
    public void cambiarPassword(
            String correo,
            CambiarPasswordRequest request) {

        // Buscar al usuario autenticado
        Usuario usuario = usuarioRepository
                .findByCorreo(correo.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "No se encontró el usuario autenticado."
                ));

        // Comprobar que el usuario esté activo
        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "El usuario está inactivo."
            );
        }

        // Verificar la contraseña actual
        if (!passwordEncoder.matches(
                request.passwordActual(),
                usuario.getPasswordHash())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La contraseña actual es incorrecta."
            );
        }

        // Evitar que se repita la misma contraseña
        if (passwordEncoder.matches(
                request.passwordNueva(),
                usuario.getPasswordHash())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La nueva contraseña debe ser diferente a la actual."
            );
        }

        // Cifrar y guardar la nueva contraseña
        usuario.setPasswordHash(
                passwordEncoder.encode(request.passwordNueva())
        );

        // Ya no necesita cambiar la contraseña
        usuario.setDebeCambiarPassword(false);

        usuarioRepository.save(usuario);
    }
}