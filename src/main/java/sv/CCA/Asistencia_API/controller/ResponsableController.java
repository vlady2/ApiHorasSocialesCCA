package sv.CCA.Asistencia_API.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import sv.CCA.Asistencia_API.dto.RegistroResponsableRequest;
import sv.CCA.Asistencia_API.dto.ResponsableResponse;
import sv.CCA.Asistencia_API.service.ResponsableService;

@RestController
@RequestMapping("/api/responsables")
@PreAuthorize("hasAnyRole('DIRECTOR', 'SUBDIRECTOR')")
public class ResponsableController {

    private final ResponsableService responsableService;

    public ResponsableController(ResponsableService responsableService) {
        this.responsableService = responsableService;
    }

    @PostMapping
    public ResponseEntity<ResponsableResponse> registrar(
            @Valid @RequestBody RegistroResponsableRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(responsableService.registrar(request));
    }

    @GetMapping
    public ResponseEntity<List<ResponsableResponse>> listar() {

        return ResponseEntity.ok(responsableService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponsableResponse> buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(responsableService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponsableResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody RegistroResponsableRequest request) {

        return ResponseEntity.ok(
                responsableService.actualizar(id, request));
    }

    @PatchMapping("/{id}/desactivar")
    public ResponseEntity<ResponsableResponse> desactivar(
            @PathVariable Long id) {

        return ResponseEntity.ok(responsableService.desactivar(id));
    }

    @PatchMapping("/{id}/activar")
    public ResponseEntity<ResponsableResponse> activar(
            @PathVariable Long id) {

        return ResponseEntity.ok(responsableService.activar(id));
    }
}