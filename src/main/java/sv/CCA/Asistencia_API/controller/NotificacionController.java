package sv.CCA.Asistencia_API.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import sv.CCA.Asistencia_API.dto.RegistroNotificacionRequest;
import sv.CCA.Asistencia_API.dto.NotificacionResponse;
import sv.CCA.Asistencia_API.service.NotificacionService;

@RestController
@RequestMapping("/api/notificaciones")
@PreAuthorize("hasAnyRole('DIRECTOR','SUBDIRECTOR')")
public class NotificacionController {

    private final NotificacionService notificacionService;

    public NotificacionController(NotificacionService notificacionService) {
        this.notificacionService = notificacionService;
    }

    // Registrar una notificación
    @PostMapping
    public ResponseEntity<NotificacionResponse> registrar(
            @Valid @RequestBody RegistroNotificacionRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(notificacionService.registrar(request));
    }

    // Consultar todas las notificaciones
    @GetMapping
    public ResponseEntity<List<NotificacionResponse>> listarTodas() {

        return ResponseEntity.ok(notificacionService.listarTodas());
    }

    // Consultar una notificación por ID
    @GetMapping("/{id}")
    public ResponseEntity<NotificacionResponse> buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(notificacionService.buscarPorId(id));
    }

    // Consultar notificaciones de un estudiante
    @GetMapping("/estudiante/{estudianteId}")
    public ResponseEntity<List<NotificacionResponse>> listarPorEstudiante(
            @PathVariable Long estudianteId) {

        return ResponseEntity.ok(
                notificacionService.listarPorEstudiante(estudianteId));
    }
}