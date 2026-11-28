package sv.CCA.Asistencia_API.controller;

import org.springframework.security.core.Authentication;
import sv.CCA.Asistencia_API.dto.CambiarPasswordRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import sv.CCA.Asistencia_API.dto.LoginRequest;
import sv.CCA.Asistencia_API.dto.LoginResponse;
import sv.CCA.Asistencia_API.service.AuthService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {

        LoginResponse respuesta = authService.login(request);

        return ResponseEntity.ok(respuesta);
    }

    @PatchMapping("/cambiar-password")
    public ResponseEntity<String> cambiarPassword(
            @Valid @RequestBody CambiarPasswordRequest request,
            Authentication authentication) {

        authService.cambiarPassword(
                authentication.getName(),
                request
        );

        return ResponseEntity.ok(
                "La contraseña se actualizó correctamente."
        );
    }
}