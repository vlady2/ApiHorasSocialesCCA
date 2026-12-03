package sv.CCA.Asistencia_API.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import sv.CCA.Asistencia_API.dto.MatriculaEstadoRequest;
import sv.CCA.Asistencia_API.dto.RegistroMatriculaRequest;
import sv.CCA.Asistencia_API.dto.MatriculaResponse;
import sv.CCA.Asistencia_API.service.MatriculaService;

@RestController
@RequestMapping("/api/matriculas")
@PreAuthorize("hasAnyRole('DIRECTOR', 'SUBDIRECTOR')")
public class MatriculaController {

    private final MatriculaService matriculaService;

    public MatriculaController(MatriculaService matriculaService) {
        this.matriculaService = matriculaService;
    }

    @PostMapping
    public ResponseEntity<MatriculaResponse> registrar(
            @Valid @RequestBody RegistroMatriculaRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(matriculaService.registrar(request));
    }

    @GetMapping
    public ResponseEntity<List<MatriculaResponse>> listar() {

        return ResponseEntity.ok(matriculaService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MatriculaResponse> buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(matriculaService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MatriculaResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody RegistroMatriculaRequest request) {

        return ResponseEntity.ok(
                matriculaService.actualizar(id, request));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<MatriculaResponse> cambiarEstado(
            @PathVariable Long id,
            @Valid @RequestBody MatriculaEstadoRequest request) {

        return ResponseEntity.ok(
                matriculaService.cambiarEstado(id, request.getEstado()));
    }

    @GetMapping("/estudiante/{estudianteId}")
    public ResponseEntity<List<MatriculaResponse>> listarPorEstudiante(
            @PathVariable Long estudianteId) {

        return ResponseEntity.ok(
                matriculaService.listarPorEstudiante(estudianteId));
    }

    @GetMapping("/seccion/{seccionId}/periodo/{periodoId}")
    public ResponseEntity<List<MatriculaResponse>> listarPorSeccionYPeriodo(
            @PathVariable Long seccionId,
            @PathVariable Long periodoId) {

        return ResponseEntity.ok(
                matriculaService.listarPorSeccionYPeriodo(
                        seccionId, periodoId));
    }

    @GetMapping("/periodo/{periodoId}")
    public ResponseEntity<List<MatriculaResponse>> listarPorPeriodo(
            @PathVariable Long periodoId) {

        return ResponseEntity.ok(
                matriculaService.listarPorPeriodo(periodoId));
    }
}