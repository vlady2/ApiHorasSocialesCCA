/*package sv.CCA.Asistencia_API.controller;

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

import sv.CCA.Asistencia_API.dto.AudGeneralResponse;
import sv.CCA.Asistencia_API.dto.RegistroAudGeneralRequest;
import sv.CCA.Asistencia_API.entity.AudGeneral;
import sv.CCA.Asistencia_API.service.AudGeneralService;

@RestController
@RequestMapping("/api/auditoriaGeneral")
public class AudGeneralController {

    private final AudGeneralService audGeneralService;

    public AudGeneralController(AudGeneralService audGeneralService) {
        this.audGeneralService = audGeneralService;
    }

    @GetMapping
    public List<AudGeneralResponse> listar() {
        return audGeneralService.listar().stream().map(this::convertirRespuesta).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<AudGeneralResponse> buscarPorId(@PathVariable Long id) {
        AudGeneral audGeneral = audGeneralService.buscarPorId(id);
        if (audGeneral == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(convertirRespuesta(audGeneral));
    }

    @PostMapping
    public ResponseEntity<AudGeneralResponse> guardar(@Valid @RequestBody RegistroAudGeneralRequest solicitud) {
        AudGeneral audGeneral = audGeneralService.guardar(solicitud);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertirRespuesta(audGeneral));
    }

    private AudGeneralResponse convertirRespuesta(AudGeneral audGeneral) {
        return new AudGeneralResponse(
            audGeneral.getId(),
            audGeneral.getUsuario().getId(),
            audGeneral.getUsuario().getNombreCompleto(),
            audGeneral.getAccion(),
            audGeneral.getEntidad(),
            audGeneral.getEntidadId(),
            audGeneral.getDetalle(),
            audGeneral.getFecha()
        );
    }
}*/