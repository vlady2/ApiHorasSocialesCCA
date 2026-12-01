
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

import sv.CCA.Asistencia_API.dto.RegistroAsignaturaRequest;
import sv.CCA.Asistencia_API.dto.AsignaturaResponse;
import sv.CCA.Asistencia_API.entity.Asignatura;
import sv.CCA.Asistencia_API.service.AsignaturaService;

@RestController
@RequestMapping("/api/asignaturas")
public class AsignaturaController {

    private final AsignaturaService asignaturaService;

    public AsignaturaController(AsignaturaService asignaturaService) {
        this.asignaturaService = asignaturaService;
    }

    @GetMapping
    public List<AsignaturaResponse> listar() {

        return asignaturaService.listar().stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<AsignaturaResponse> buscarPorId(@PathVariable Long id) {

        Asignatura asignatura = asignaturaService.buscarPorId(id);

        if (asignatura == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertirRespuesta(asignatura));
    }

    @PreAuthorize("hasAnyRole('DIRECTOR', 'SUBDIRECTOR')")
    @PostMapping
    public ResponseEntity<AsignaturaResponse> guardar(
            @Valid @RequestBody RegistroAsignaturaRequest solicitud) {

        Asignatura asignatura = asignaturaService.guardar(solicitud);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(convertirRespuesta(asignatura));
    }

    @PreAuthorize("hasAnyRole('DIRECTOR', 'SUBDIRECTOR')")
    @PutMapping("/{id}")
    public ResponseEntity<AsignaturaResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody RegistroAsignaturaRequest solicitud) {

        Asignatura asignatura = asignaturaService.actualizar(id, solicitud);

        if (asignatura == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertirRespuesta(asignatura));
    }

    @PreAuthorize("hasAnyRole('DIRECTOR', 'SUBDIRECTOR')")
    @PatchMapping("/{id}/desactivar")
    public ResponseEntity<AsignaturaResponse> desactivar(@PathVariable Long id) {

        Asignatura asignatura = asignaturaService.desactivar(id);

        if (asignatura == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertirRespuesta(asignatura));
    }

    @PreAuthorize("hasAnyRole('DIRECTOR', 'SUBDIRECTOR')")
    @PatchMapping("/{id}/activar")
    public ResponseEntity<AsignaturaResponse> activar(@PathVariable Long id) {

        Asignatura asignatura = asignaturaService.activar(id);

        if (asignatura == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertirRespuesta(asignatura));
    }

    private AsignaturaResponse convertirRespuesta(Asignatura asignatura) {

        return new AsignaturaResponse(
            asignatura.getId(),
            asignatura.getNombre(),
            asignatura.getCodigo(),
            asignatura.getDescripcion(),
            Boolean.TRUE.equals(asignatura.getActiva())
        );
    }
}