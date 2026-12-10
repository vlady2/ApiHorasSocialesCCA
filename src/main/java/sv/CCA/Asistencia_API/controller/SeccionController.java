package sv.CCA.Asistencia_API.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import sv.CCA.Asistencia_API.dto.RegistroSeccionRequest;
import sv.CCA.Asistencia_API.dto.SeccionResponse;
import sv.CCA.Asistencia_API.entity.Seccion;
import sv.CCA.Asistencia_API.service.SeccionService;

@RestController
@RequestMapping("/api/secciones")
public class SeccionController {

    private final SeccionService seccionService;

    public SeccionController(SeccionService seccionService) {
        this.seccionService = seccionService;
    }

    // Listar secciones
    @GetMapping
    @PreAuthorize("hasAnyRole('DIRECTOR', 'SUBDIRECTOR', 'DOCENTE')")
    public List<SeccionResponse> listar() {

        return seccionService.listar().stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    // Buscar sección por ID
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('DIRECTOR', 'SUBDIRECTOR', 'DOCENTE')")
    public ResponseEntity<SeccionResponse> buscarPorId(
            @PathVariable Long id) {

        Seccion seccion = seccionService.buscarPorId(id);

        if (seccion == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertirRespuesta(seccion));
    }

    // Registrar sección
    @PreAuthorize("hasAnyRole('DIRECTOR', 'SUBDIRECTOR')")
    @PostMapping
    public ResponseEntity<SeccionResponse> guardar(
            @Valid @RequestBody RegistroSeccionRequest solicitud) {

        Seccion seccion = seccionService.guardar(solicitud);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(convertirRespuesta(seccion));
    }

    // Actualizar sección
    @PreAuthorize("hasAnyRole('DIRECTOR', 'SUBDIRECTOR')")
    @PutMapping("/{id}")
    public ResponseEntity<SeccionResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody RegistroSeccionRequest solicitud) {

        Seccion seccion = seccionService.actualizar(id, solicitud);

        if (seccion == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertirRespuesta(seccion));
    }

    // Desactivar sección
    @PreAuthorize("hasAnyRole('DIRECTOR', 'SUBDIRECTOR')")
    @PatchMapping("/{id}/desactivar")
    public ResponseEntity<SeccionResponse> desactivar(
            @PathVariable Long id) {

        Seccion seccion = seccionService.desactivar(id);

        if (seccion == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertirRespuesta(seccion));
    }

    // Activar sección
    @PreAuthorize("hasAnyRole('DIRECTOR', 'SUBDIRECTOR')")
    @PatchMapping("/{id}/activar")
    public ResponseEntity<SeccionResponse> activar(
            @PathVariable Long id) {

        Seccion seccion = seccionService.activar(id);

        if (seccion == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertirRespuesta(seccion));
    }

    // Convertir entidad a DTO de respuesta
    private SeccionResponse convertirRespuesta(Seccion seccion) {

        return new SeccionResponse(
            seccion.getId(),
            seccion.getNivelEducativo().getId(),
            seccion.getNivelEducativo().getNombre(),
            seccion.getNombre(),
            seccion.getGrado(),
            Boolean.TRUE.equals(seccion.getActivo())
        );
    }
}