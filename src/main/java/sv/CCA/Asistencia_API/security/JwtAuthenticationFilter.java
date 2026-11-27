
package sv.CCA.Asistencia_API.security;

import java.io.IOException;
import java.util.Collections;
import java.util.Locale;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import sv.CCA.Asistencia_API.service.JwtService;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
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

        try {

            // Obtener información del token
            Claims claims = jwtService.obtenerClaims(token);

            String correo = claims.getSubject();

            String rolNombre = claims.get(
                "rolNombre",
                String.class
            );

            // Verificar que el token tenga correo y rol
            if (correo != null &&
                !correo.isBlank() &&
                rolNombre != null &&
                !rolNombre.isBlank() &&
                SecurityContextHolder.getContext()
                    .getAuthentication() == null) {

                // Normalizar nombre del rol
                rolNombre = rolNombre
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
                        correo,
                        null,
                        Collections.singletonList(autoridad)
                    );

                SecurityContextHolder.getContext()
                    .setAuthentication(autenticacion);
            }

        } catch (Exception e) {

            // Si el token es inválido, no autenticar al usuario
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }
}