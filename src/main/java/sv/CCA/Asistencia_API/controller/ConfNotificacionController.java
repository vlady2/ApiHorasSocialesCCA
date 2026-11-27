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

import sv.CCA.Asistencia_API.dto.ConfNotificacionResponse;
import sv.CCA.Asistencia_API.dto.MatriculaResponse;
import sv.CCA.Asistencia_API.dto.NotificacionResponse;
import sv.CCA.Asistencia_API.dto.RegistroConfNotificacionRequest;
import sv.CCA.Asistencia_API.dto.RegistroMatriculaRequest;
import sv.CCA.Asistencia_API.dto.RegistroNotificacionRequest;
import sv.CCA.Asistencia_API.entity.ConfNotificacion;
import sv.CCA.Asistencia_API.entity.Matricula;
import sv.CCA.Asistencia_API.service.ConfNotificacionService;
import sv.CCA.Asistencia_API.service.MatriculaService;

@RestController
@RequestMapping("/api/ConfiguracionNotificacion")
public class ConfNotificacionController {

    private final ConfNotificacionService confNotificacionService;

    public ConfNotificacionController(ConfNotificacionService confNotificacionService) {
        this.confNotificacionService = confNotificacionService;
    }

    @GetMapping
    public List<ConfNotificacionResponse> listar() {
        return confNotificacionService.listar().stream().map(this::convertirRespuesta).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ConfNotificacionResponse> buscarPorId(@PathVariable Long id) {
        ConfNotificacion cNotificacion = confNotificacionService.buscarPorId(id);
        if (cNotificacion == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(convertirRespuesta(cNotificacion));
    }

    @PostMapping
    public ResponseEntity<ConfNotificacionResponse> guardar(@Valid @RequestBody RegistroConfNotificacionRequest solicitud) {
        ConfNotificacion cNotificacion = confNotificacionService.guardar(solicitud);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertirRespuesta(cNotificacion));
    }

    private ConfNotificacionResponse convertirRespuesta(ConfNotificacion cNotificacion) {
        return new ConfNotificacionResponse(
            cNotificacion.getId(),
            cNotificacion.getEvento(),
            cNotificacion.getCanal(),
            cNotificacion.getHabilitada()
        );
    }
}