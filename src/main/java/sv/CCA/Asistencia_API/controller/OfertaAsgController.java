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

import sv.CCA.Asistencia_API.dto.OfertaAsgResponse;
import sv.CCA.Asistencia_API.dto.RegistroOfertaAsgRequest;
import sv.CCA.Asistencia_API.entity.OfertaAsg;
import sv.CCA.Asistencia_API.service.OfertaAsgService;

@RestController
@RequestMapping("/api/OfertasAsignatura")
public class OfertaAsgController {

    private final OfertaAsgService ofertaAsgService;

    public OfertaAsgController(OfertaAsgService ofertaAsgService) {
        this.ofertaAsgService = ofertaAsgService;
    }

    @GetMapping
    public List<OfertaAsgResponse> listar() {
        return ofertaAsgService.listar().stream().map(this::convertirRespuesta).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<OfertaAsgResponse> buscarPorId(@PathVariable Long id) {
        OfertaAsg ofertaAsg = ofertaAsgService.buscarPorId(id);
        if (ofertaAsg == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(convertirRespuesta(ofertaAsg));
    }

    @PostMapping
    public ResponseEntity<OfertaAsgResponse> guardar(@Valid @RequestBody RegistroOfertaAsgRequest solicitud) {
        OfertaAsg ofertaAsg = ofertaAsgService.guardar(solicitud);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertirRespuesta(ofertaAsg));
    }

    private OfertaAsgResponse convertirRespuesta(OfertaAsg ofertaAsg) {
        return new OfertaAsgResponse(
            ofertaAsg.getId(),
            ofertaAsg.getAsignatura().getId(),
            ofertaAsg.getAsignatura().getNombre(),
            ofertaAsg.getSeccion().getId(),
            ofertaAsg.getSeccion().getNombre(),
            ofertaAsg.getPEscolar().getId(),
            ofertaAsg.getActiva()
        );
    }
}