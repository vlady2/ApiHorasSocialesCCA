package sv.CCA.Asistencia_API.security;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expiration;

    private SecretKey getKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String generarToken(String correo, Long rolId) {

        Date fechaActual = new Date();
        Date fechaExpiracion =
            new Date(fechaActual.getTime() + expiration);

        return Jwts.builder()
            .subject(correo)
            .claim("rolId", rolId)
            .issuedAt(fechaActual)
            .expiration(fechaExpiracion)
            .signWith(getKey())
            .compact();
    }

    public String obtenerCorreo(String token) {
        return obtenerClaims(token).getSubject();
    }

    public Claims obtenerClaims(String token) {

        return Jwts.parser()
            .verifyWith(getKey())
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }

    public long obtenerExpiracion() {
        return expiration;
    }
}