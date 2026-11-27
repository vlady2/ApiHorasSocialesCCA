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

import sv.CCA.Asistencia_API.dto.NotificacionResponse;
import sv.CCA.Asistencia_API.dto.RegistroNotificacionRequest;
import sv.CCA.Asistencia_API.entity.Notificacion;
import sv.CCA.Asistencia_API.service.NotificacionService;

@RestController
@RequestMapping("/api/notificaciones")
public class NotificacionController {

    private final NotificacionService notificacionService;

    public NotificacionController(NotificacionService notificacionService) {
        this.notificacionService = notificacionService;
    }

    @GetMapping
    public List<NotificacionResponse> listar() {
        return notificacionService.listar().stream().map(this::convertirRespuesta).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<NotificacionResponse> buscarPorId(@PathVariable Long id) {
        Notificacion notificacion = notificacionService.buscarPorId(id);
        if (notificacion == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(convertirRespuesta(notificacion));
    }

    @PostMapping
    public ResponseEntity<NotificacionResponse> guardar(@Valid @RequestBody RegistroNotificacionRequest solicitud) {
        Notificacion notificacion = notificacionService.guardar(solicitud);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertirRespuesta(notificacion));
    }

    private NotificacionResponse convertirRespuesta(Notificacion notificacion) {
        return new NotificacionResponse(
            notificacion.getId(),
            notificacion.getEstudiante().getId(),
            notificacion.getEstudiante().getNombres(),
            notificacion.getResponsable().getId(),
            notificacion.getResponsable().getNombres(),
            notificacion.getAsistencia().getId(),
            notificacion.getIncidencia().getId(),
            notificacion.getIncidencia().getDescripcion(),
            notificacion.getSesion().getId(),
            notificacion.getEvento(),
            notificacion.getMensaje(),
            notificacion.getCreadoEN()
        );
    }
}