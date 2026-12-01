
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
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import sv.CCA.Asistencia_API.dto.RegistroPeriodoEscolarRequest;
import sv.CCA.Asistencia_API.dto.PeriodoEscolarResponse;
import sv.CCA.Asistencia_API.entity.PeriodoEscolar;
import sv.CCA.Asistencia_API.service.PeriodoEscolarService;

@RestController
@RequestMapping("/api/periodosEscolar")
public class PeriodoEscolarController {

    private final PeriodoEscolarService periodoEscolarService;

    public PeriodoEscolarController(PeriodoEscolarService periodoEscolarService) {
        this.periodoEscolarService = periodoEscolarService;
    }

    @GetMapping
    public List<PeriodoEscolarResponse> listar() {

        return periodoEscolarService.listar().stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<PeriodoEscolarResponse> buscarPorId(@PathVariable Long id) {

        PeriodoEscolar periodo = periodoEscolarService.buscarPorId(id);

        if (periodo == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertirRespuesta(periodo));
    }

    @PreAuthorize("hasAnyRole('DIRECTOR', 'SUBDIRECTOR')")
    @PostMapping
    public ResponseEntity<PeriodoEscolarResponse> guardar(
            @Valid @RequestBody RegistroPeriodoEscolarRequest solicitud) {

        PeriodoEscolar periodo = periodoEscolarService.guardar(solicitud);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(convertirRespuesta(periodo));
    }

    @PreAuthorize("hasAnyRole('DIRECTOR', 'SUBDIRECTOR')")
    @PutMapping("/{id}")
    public ResponseEntity<PeriodoEscolarResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody RegistroPeriodoEscolarRequest solicitud) {

        PeriodoEscolar periodo = periodoEscolarService.actualizar(id, solicitud);

        if (periodo == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertirRespuesta(periodo));
    }

    @PreAuthorize("hasAnyRole('DIRECTOR', 'SUBDIRECTOR')")
    @PatchMapping("/{id}/desactivar")
    public ResponseEntity<PeriodoEscolarResponse> desactivar(@PathVariable Long id) {

        PeriodoEscolar periodo = periodoEscolarService.desactivar(id);

        if (periodo == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertirRespuesta(periodo));
    }

    @PreAuthorize("hasAnyRole('DIRECTOR', 'SUBDIRECTOR')")
    @PatchMapping("/{id}/activar")
    public ResponseEntity<PeriodoEscolarResponse> activar(@PathVariable Long id) {

        PeriodoEscolar periodo = periodoEscolarService.activar(id);

        if (periodo == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertirRespuesta(periodo));
    }

    private PeriodoEscolarResponse convertirRespuesta(PeriodoEscolar periodo) {

        return new PeriodoEscolarResponse(
            periodo.getId(),
            periodo.getNombre(),
            periodo.getFechaInicio(),
            periodo.getFechaFin(),
            Boolean.TRUE.equals(periodo.getActivo()),
            periodo.getCreadoEn()
        );
    }
}