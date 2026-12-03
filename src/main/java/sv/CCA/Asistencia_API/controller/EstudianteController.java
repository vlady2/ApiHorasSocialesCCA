
package sv.CCA.Asistencia_API.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import sv.CCA.Asistencia_API.dto.RegistroEstudianteRequest;
import sv.CCA.Asistencia_API.dto.EstudianteResponse;
import sv.CCA.Asistencia_API.service.EstudianteService;

@RestController
@RequestMapping("/api/estudiantes")
@PreAuthorize("hasAnyRole('DIRECTOR', 'SUBDIRECTOR')")
public class EstudianteController {

    private final EstudianteService estudianteService;

    public EstudianteController(EstudianteService estudianteService) {
        this.estudianteService = estudianteService;
    }

    @PostMapping
    public ResponseEntity<EstudianteResponse> registrar(
            @Valid @RequestBody RegistroEstudianteRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(estudianteService.registrar(request));
    }

    @GetMapping
    public ResponseEntity<List<EstudianteResponse>> listar() {

        return ResponseEntity.ok(estudianteService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EstudianteResponse> buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(estudianteService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EstudianteResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody RegistroEstudianteRequest request) {

        return ResponseEntity.ok(
                estudianteService.actualizar(id, request));
    }

    @PatchMapping("/{id}/desactivar")
    public ResponseEntity<EstudianteResponse> desactivar(
            @PathVariable Long id) {

        return ResponseEntity.ok(estudianteService.desactivar(id));
    }

    @PatchMapping("/{id}/activar")
    public ResponseEntity<EstudianteResponse> activar(
            @PathVariable Long id) {

        return ResponseEntity.ok(estudianteService.activar(id));
    }
}