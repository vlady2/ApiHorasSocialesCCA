package sv.CCA.Asistencia_API.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import sv.CCA.Asistencia_API.dto.RegistroAsignacionSecRequest;
import sv.CCA.Asistencia_API.dto.AsignacionSecResponse;
import sv.CCA.Asistencia_API.entity.AsignacionSec;
import sv.CCA.Asistencia_API.service.AsignacionSecService;

@RestController
@RequestMapping("/api/asignacionesSeccion")
public class AsignacionSecController {

    private final AsignacionSecService asignacionService;

    public AsignacionSecController(AsignacionSecService asignacionService) {
        this.asignacionService = asignacionService;
    }

    // LISTAR ASIGNACIONES
    @GetMapping
    public ResponseEntity<List<AsignacionSecResponse>> listar() {

        List<AsignacionSecResponse> respuesta =
            asignacionService.listar()
                .stream()
                .map(this::convertirResponse)
                .toList();

        return ResponseEntity.ok(respuesta);
    }

    // BUSCAR ASIGNACION POR ID
    @GetMapping("/{id}")
    public ResponseEntity<AsignacionSecResponse> buscarPorId(
            @PathVariable Long id) {

        AsignacionSec asignacion = asignacionService.buscarPorId(id);

        if (asignacion == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertirResponse(asignacion));
    }

    // REGISTRAR ASIGNACION
    @PostMapping
    @PreAuthorize("hasAnyRole('DIRECTOR', 'SUBDIRECTOR')")
    public ResponseEntity<AsignacionSecResponse> guardar(
            @Valid @RequestBody RegistroAsignacionSecRequest solicitud) {

        AsignacionSec asignacion = asignacionService.guardar(solicitud);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(convertirResponse(asignacion));
    }

    // ACTUALIZAR ASIGNACION
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('DIRECTOR', 'SUBDIRECTOR')")
    public ResponseEntity<AsignacionSecResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody RegistroAsignacionSecRequest solicitud) {

        AsignacionSec asignacion =
            asignacionService.actualizar(id, solicitud);

        if (asignacion == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertirResponse(asignacion));
    }

    // DESACTIVAR ASIGNACION
    @PatchMapping("/{id}/desactivar")
    @PreAuthorize("hasAnyRole('DIRECTOR', 'SUBDIRECTOR')")
    public ResponseEntity<AsignacionSecResponse> desactivar(
            @PathVariable Long id) {

        AsignacionSec asignacion = asignacionService.desactivar(id);

        if (asignacion == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertirResponse(asignacion));
    }

    // ACTIVAR ASIGNACION
    @PatchMapping("/{id}/activar")
    @PreAuthorize("hasAnyRole('DIRECTOR', 'SUBDIRECTOR')")
    public ResponseEntity<AsignacionSecResponse> activar(
            @PathVariable Long id) {

        AsignacionSec asignacion = asignacionService.activar(id);

        if (asignacion == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertirResponse(asignacion));
    }

    // CONVERTIR ENTIDAD A RESPONSE
    private AsignacionSecResponse convertirResponse(
            AsignacionSec asignacion) {

        return new AsignacionSecResponse(
            asignacion.getId(),
            asignacion.getUsuario().getId(),
            asignacion.getUsuario().getNombres() + " "
                + asignacion.getUsuario().getApellidos(),
            asignacion.getSeccion().getId(),
            asignacion.getSeccion().getNombre(),
            asignacion.getSeccion().getGrado(),
            asignacion.getPeriodo().getId(),
            asignacion.getPeriodo().getNombre(),
            asignacion.getFechaAsignacion(),
            Boolean.TRUE.equals(asignacion.getActivo())
        );
    }
}