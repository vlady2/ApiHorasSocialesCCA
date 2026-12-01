package sv.CCA.Asistencia_API.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import sv.CCA.Asistencia_API.dto.DocenteOftResponse;
import sv.CCA.Asistencia_API.dto.RegistroDocenteOftRequest;
import sv.CCA.Asistencia_API.entity.DocenteOft;
import sv.CCA.Asistencia_API.service.DocenteOftService;

@RestController
@RequestMapping("/api/docentesOferta")
public class DocenteOftController {

    private final DocenteOftService docenteOftService;

    public DocenteOftController(
            DocenteOftService docenteOftService) {
        this.docenteOftService = docenteOftService;
    }

    // Listar todas las asignaciones
    @GetMapping
    public List<DocenteOftResponse> listar() {

        return docenteOftService.listar()
            .stream()
            .map(this::convertirRespuesta)
            .toList();
    }

    // Buscar una asignación por ID
    @GetMapping("/{id}")
    public ResponseEntity<DocenteOftResponse> buscarPorId(
            @PathVariable Long id) {

        DocenteOft asignacion =
            docenteOftService.buscarPorId(id);

        if (asignacion == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertirRespuesta(asignacion));
    }

    // Registrar una asignación
    @PostMapping
    @PreAuthorize("hasAnyRole('DIRECTOR', 'SUBDIRECTOR')")
    public ResponseEntity<DocenteOftResponse> guardar(
            @Valid @RequestBody RegistroDocenteOftRequest solicitud) {

        DocenteOft asignacion =
            docenteOftService.guardar(solicitud);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(convertirRespuesta(asignacion));
    }

    // Actualizar una asignación
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('DIRECTOR', 'SUBDIRECTOR')")
    public ResponseEntity<DocenteOftResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody RegistroDocenteOftRequest solicitud) {

        DocenteOft asignacion =
            docenteOftService.actualizar(id, solicitud);

        if (asignacion == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertirRespuesta(asignacion));
    }

    // Desactivar una asignación
    @PatchMapping("/{id}/desactivar")
    @PreAuthorize("hasAnyRole('DIRECTOR', 'SUBDIRECTOR')")
    public ResponseEntity<DocenteOftResponse> desactivar(
            @PathVariable Long id) {

        DocenteOft asignacion =
            docenteOftService.desactivar(id);

        if (asignacion == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertirRespuesta(asignacion));
    }

    // Activar una asignación
    @PatchMapping("/{id}/activar")
    @PreAuthorize("hasAnyRole('DIRECTOR', 'SUBDIRECTOR')")
    public ResponseEntity<DocenteOftResponse> activar(
            @PathVariable Long id) {

        DocenteOft asignacion =
            docenteOftService.activar(id);

        if (asignacion == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertirRespuesta(asignacion));
    }

    // Convertir entidad a DTO de respuesta
    private DocenteOftResponse convertirRespuesta(
            DocenteOft asignacion) {

        return new DocenteOftResponse(
            asignacion.getId(),
            asignacion.getUsuario().getId(),
            asignacion.getUsuario().getNombres()
                + " " + asignacion.getUsuario().getApellidos(),
            asignacion.getOferta().getId(),
            asignacion.getOferta().getAsignatura().getNombre(),
            asignacion.getOferta().getSeccion().getNombre(),
            asignacion.getOferta().getPeriodo().getId(),
            asignacion.getFechaAsignacion(),
            asignacion.getActivo()
        );
    }
}