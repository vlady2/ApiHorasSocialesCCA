package sv.CCA.Asistencia_API.service;

// Imports de Spring
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import sv.CCA.Asistencia_API.dto.LoginRequest;
import sv.CCA.Asistencia_API.dto.LoginResponse;
import sv.CCA.Asistencia_API.entity.Usuario;
import sv.CCA.Asistencia_API.repository.UsuarioRepository;
import sv.CCA.Asistencia_API.security.JwtService;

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

        // Comprobar si el usuario está activo
        if (!usuario.getActivo()) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "El usuario está inactivo"
            );
        }

        // Comparar contraseña ingresada con el hash almacenado
        if (!passwordEncoder.matches(
                request.password(),
                usuario.getPasswordHash())) {

            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Credenciales incorrectas"
            );
        }

        // Obtener ID del rol
        Long rolId = usuario.getRol().getId();

        // Generar token
        String token = jwtService.generarToken(
            usuario.getCorreo(),
            rolId
        );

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
}