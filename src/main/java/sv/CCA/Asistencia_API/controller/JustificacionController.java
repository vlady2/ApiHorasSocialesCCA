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

import sv.CCA.Asistencia_API.dto.JustificacionResponse;
import sv.CCA.Asistencia_API.dto.RegistroJustificacionRequest;
import sv.CCA.Asistencia_API.entity.Justificacion;
import sv.CCA.Asistencia_API.service.JustificacionService;

@RestController
@RequestMapping("/api/justificaciones")
public class JustificacionController {

    private final JustificacionService justificacionService;

    public JustificacionController(JustificacionService justificacionService) {
        this.justificacionService = justificacionService;
    }

    @GetMapping
    public List<JustificacionResponse> listar() {
        return justificacionService.listar().stream().map(this::convertirRespuesta).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<JustificacionResponse> buscarPorId(@PathVariable Long id) {
        Justificacion justificacion = justificacionService.buscarPorId(id);
        if (justificacion == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(convertirRespuesta(justificacion));
    }

    @PostMapping
    public ResponseEntity<JustificacionResponse> guardar(@Valid @RequestBody RegistroJustificacionRequest solicitud) {
        Justificacion justificacion = justificacionService.guardar(solicitud);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertirRespuesta(justificacion));
    }

    private JustificacionResponse convertirRespuesta(Justificacion justificacion) {
        return new JustificacionResponse(
            justificacion.getId(),
            justificacion.getAsistencia().getId(),
            justificacion.getAsistencia().getObservacion(),
            justificacion.getEstudianteSolicita().getId(),
            justificacion.getEstudianteSolicita().getNombres(),
            justificacion.getDescripcion(),
            justificacion.getDocURL(),
            justificacion.getEstado(),
            justificacion.getUsuarioRevisa().getId(),
            justificacion.getUsuarioRevisa().getNombreCompleto(),
            justificacion.getFechaSolicitud(),
            justificacion.getFechaRevicion(),
            justificacion.getObservacion()
        );
    }
}