
package sv.CCA.Asistencia_API.security;

import java.io.IOException;
import java.util.Collections;
import java.util.Locale;
import java.util.Optional;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import sv.CCA.Asistencia_API.entity.Usuario;
import sv.CCA.Asistencia_API.repository.UsuarioRepository;
import sv.CCA.Asistencia_API.service.JwtService;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            UsuarioRepository usuarioRepository) {

        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String encabezado = request.getHeader("Authorization");

        // Verificar si existe el token
        if (encabezado == null ||
                !encabezado.startsWith("Bearer ")) {

            filterChain.doFilter(request, response);
            return;
        }

        String token = encabezado.substring(7);

        Claims claims;

        // Validar y obtener información del token
        try {

            claims = jwtService.obtenerClaims(token);

        } catch (JwtException | IllegalArgumentException e) {

            SecurityContextHolder.clearContext();

            filterChain.doFilter(request, response);
            return;
        }

        String correo = claims.getSubject();

        // Verificar que exista un correo válido
        if (correo == null ||
                correo.isBlank() ||
                SecurityContextHolder.getContext()
                        .getAuthentication() != null) {

            filterChain.doFilter(request, response);
            return;
        }

        // Buscar al usuario directamente en la base de datos
        Optional<Usuario> usuarioEncontrado =
                usuarioRepository.findByCorreo(correo);

        if (usuarioEncontrado.isPresent()) {

            Usuario usuario = usuarioEncontrado.get();

            // Comprobar que el usuario esté activo
            if (Boolean.TRUE.equals(usuario.getActivo())
                    && usuario.getRol() != null
                    && usuario.getRol().getNombre() != null) {
                
                // Verificar si el usuario debe cambiar su contraseña
                if (Boolean.TRUE.equals(usuario.getDebeCambiarPassword())) {

                    String ruta = request.getServletPath();

                    boolean esCambioPassword =
                            ruta.equals("/api/auth/cambiar-password")
                            && request.getMethod().equals("PATCH");

                    boolean esPreflight =
                            request.getMethod().equals("OPTIONS");

                    if (!esCambioPassword && !esPreflight) {

                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        response.setContentType("application/json");
                        response.setCharacterEncoding("UTF-8");

                        response.getWriter().write(
                                "{\"estado\":403,"
                                + "\"error\":\"Forbidden\","
                                + "\"mensaje\":\"Debes cambiar tu contraseña antes de utilizar el sistema.\"}"
                        );

                        return;
                    }
                }
                
                // Obtener el rol actual desde MySQL
                String rolNombre = usuario.getRol()
                        .getNombre()
                        .trim()
                        .toUpperCase(Locale.ROOT);

                // Crear autoridad correspondiente
                SimpleGrantedAuthority autoridad =
                        new SimpleGrantedAuthority(
                                "ROLE_" + rolNombre
                        );

                // Crear autenticación
                UsernamePasswordAuthenticationToken autenticacion =
                        new UsernamePasswordAuthenticationToken(
                                usuario.getCorreo(),
                                null,
                                Collections.singletonList(autoridad)
                        );

                SecurityContextHolder.getContext()
                        .setAuthentication(autenticacion);
            }
        }

        filterChain.doFilter(request, response);
    }
}