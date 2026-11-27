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

import sv.CCA.Asistencia_API.dto.AuditoriaResponse;
import sv.CCA.Asistencia_API.dto.RegistroAuditoriaRequest;
import sv.CCA.Asistencia_API.entity.Auditoria;
import sv.CCA.Asistencia_API.service.AuditoriaService;

@RestController
@RequestMapping("/api/auditorias")
public class AuditoriaController {

    private final AuditoriaService auditoriaService;

    public AuditoriaController(AuditoriaService auditoriaService) {
        this.auditoriaService = auditoriaService;
    }

    @GetMapping
    public List<AuditoriaResponse> listar() {
        return auditoriaService.listar().stream().map(this::convertirRespuesta).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<AuditoriaResponse> buscarPorId(@PathVariable Long id) {
        Auditoria auditoria = auditoriaService.buscarPorId(id);
        if (auditoria == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(convertirRespuesta(auditoria));
    }

    @PostMapping
    public ResponseEntity<AuditoriaResponse> guardar(@Valid @RequestBody RegistroAuditoriaRequest solicitud) {
        Auditoria auditoria = auditoriaService.guardar(solicitud);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertirRespuesta(auditoria));
    }

    private AuditoriaResponse convertirRespuesta(Auditoria auditoria) {
        return new AuditoriaResponse(
            auditoria.getId(),
            auditoria.getAsistencia().getId(),
            auditoria.getAsistencia().getObservacion(),
            auditoria.getEstadoAnterior(),
            auditoria.getEstadoNuevo(),
            auditoria.getObservacionAnterior(),
            auditoria.getObservacionNueva(),
            auditoria.getMotivoCambio(),
            auditoria.getCambiadoPor().getId(),
            auditoria.getCambiadoPor().getNombreCompleto(),
            auditoria.getCambiadoEn()
        );
    }
}