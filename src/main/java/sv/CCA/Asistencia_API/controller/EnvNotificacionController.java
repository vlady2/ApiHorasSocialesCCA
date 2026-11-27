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

import sv.CCA.Asistencia_API.dto.EnvNotificacionResponse;
import sv.CCA.Asistencia_API.dto.RegistroEnvNotificacionRequest;
import sv.CCA.Asistencia_API.entity.EnvNotificacion;
import sv.CCA.Asistencia_API.service.EnvNotificacionService;

@RestController
@RequestMapping("/api/envioNotificacion")
public class EnvNotificacionController {

    private final EnvNotificacionService envNotificacionService;

    public EnvNotificacionController(EnvNotificacionService envNotificacionService) {
        this.envNotificacionService = envNotificacionService;
    }

    @GetMapping
    public List<EnvNotificacionResponse> listar() {
        return envNotificacionService.listar().stream().map(this::convertirRespuesta).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<EnvNotificacionResponse> buscarPorId(@PathVariable Long id) {
        EnvNotificacion envNotificacion = envNotificacionService.buscarPorId(id);
        if (envNotificacion == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(convertirRespuesta(envNotificacion));
    }

    @PostMapping
    public ResponseEntity<EnvNotificacionResponse> guardar(@Valid @RequestBody RegistroEnvNotificacionRequest solicitud) {
        EnvNotificacion envNotificacion = envNotificacionService.guardar(solicitud);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertirRespuesta(envNotificacion));
    }

    private EnvNotificacionResponse convertirRespuesta(EnvNotificacion envNotificacion) {
        return new EnvNotificacionResponse(
            envNotificacion.getId(),
            envNotificacion.getNotificacion().getId(),
            envNotificacion.getCanal(),
            envNotificacion.getDestino(),
            envNotificacion.getEstado(),
            envNotificacion.getProveedorReferencia(),
            envNotificacion.getRespuestaProveedor(),
            envNotificacion.getIntento(),
            envNotificacion.getEnviadoEn(),
            envNotificacion.getCreadoEn()
        );
    }
}