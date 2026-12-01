package sv.CCA.Asistencia_API.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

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

    // Listar todas las ofertas
    @GetMapping
    public List<OfertaAsgResponse> listar() {

        return ofertaAsgService.listar()
            .stream()
            .map(this::convertirRespuesta)
            .toList();
    }

    // Buscar una oferta por ID
    @GetMapping("/{id}")
    public ResponseEntity<OfertaAsgResponse> buscarPorId(
            @PathVariable Long id) {

        OfertaAsg oferta = ofertaAsgService.buscarPorId(id);

        if (oferta == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertirRespuesta(oferta));
    }

    // Registrar una oferta
    @PostMapping
    @PreAuthorize("hasAnyRole('DIRECTOR', 'SUBDIRECTOR')")
    public ResponseEntity<OfertaAsgResponse> guardar(
            @Valid @RequestBody RegistroOfertaAsgRequest solicitud) {

        OfertaAsg oferta = ofertaAsgService.guardar(solicitud);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(convertirRespuesta(oferta));
    }

    // Actualizar una oferta
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('DIRECTOR', 'SUBDIRECTOR')")
    public ResponseEntity<OfertaAsgResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody RegistroOfertaAsgRequest solicitud) {

        OfertaAsg oferta = ofertaAsgService.actualizar(id, solicitud);

        if (oferta == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertirRespuesta(oferta));
    }

    // Desactivar una oferta
    @PatchMapping("/{id}/desactivar")
    @PreAuthorize("hasAnyRole('DIRECTOR', 'SUBDIRECTOR')")
    public ResponseEntity<OfertaAsgResponse> desactivar(
            @PathVariable Long id) {

        OfertaAsg oferta = ofertaAsgService.desactivar(id);

        if (oferta == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertirRespuesta(oferta));
    }

    // Activar una oferta
    @PatchMapping("/{id}/activar")
    @PreAuthorize("hasAnyRole('DIRECTOR', 'SUBDIRECTOR')")
    public ResponseEntity<OfertaAsgResponse> activar(
            @PathVariable Long id) {

        OfertaAsg oferta = ofertaAsgService.activar(id);

        if (oferta == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertirRespuesta(oferta));
    }

    // Convertir entidad a DTO de respuesta
    private OfertaAsgResponse convertirRespuesta(OfertaAsg oferta) {

        return new OfertaAsgResponse(
            oferta.getId(),
            oferta.getAsignatura().getId(),
            oferta.getAsignatura().getNombre(),
            oferta.getSeccion().getId(),
            oferta.getSeccion().getNombre(),
            oferta.getPeriodo().getId(),
            oferta.getActiva()
        );
    }
}