package sv.CCA.Asistencia_API.controller;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import sv.CCA.Asistencia_API.dto.RegistroNivelEducativoRequest;
import sv.CCA.Asistencia_API.dto.NivelEducativoResponse;
import sv.CCA.Asistencia_API.entity.NivelEducativo;
import sv.CCA.Asistencia_API.service.NivelEducativoService;

@RestController
@RequestMapping("/api/nivelesEducativos")
@PreAuthorize("hasAnyRole('DIRECTOR', 'SUBDIRECTOR')")
public class NivelEducativoController {

    private final NivelEducativoService nivelEducativoService;

    public NivelEducativoController(NivelEducativoService nivelEducativoService) {
        this.nivelEducativoService = nivelEducativoService;
    }

    @GetMapping
    public List<NivelEducativoResponse> listar() {
        return nivelEducativoService.listar().stream().map(this::convertirRespuesta).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<NivelEducativoResponse> buscarPorId(@PathVariable Long id) {
        NivelEducativo nivelEducativo = nivelEducativoService.buscarPorId(id);

        if (nivelEducativo == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertirRespuesta(nivelEducativo));
    }

    @PostMapping
    public ResponseEntity<NivelEducativoResponse> guardar(
            @Valid @RequestBody RegistroNivelEducativoRequest solicitud) {

        NivelEducativo nivelEducativo = nivelEducativoService.guardar(solicitud);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(convertirRespuesta(nivelEducativo));
    }

    @PutMapping("/{id}")
    public ResponseEntity<NivelEducativoResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody RegistroNivelEducativoRequest solicitud) {

        NivelEducativo nivelEducativo = nivelEducativoService.actualizar(id, solicitud);

        if (nivelEducativo == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertirRespuesta(nivelEducativo));
    }

    private NivelEducativoResponse convertirRespuesta(NivelEducativo nivelEducativo) {
        return new NivelEducativoResponse(
            nivelEducativo.getId(),
            nivelEducativo.getNombre(),
            nivelEducativo.getDescripcion()
        );
    }
}