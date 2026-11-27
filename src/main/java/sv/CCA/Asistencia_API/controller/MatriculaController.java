package sv.CCA.Asistencia_API.controller;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import sv.CCA.Asistencia_API.dto.MatriculaResponse;
import sv.CCA.Asistencia_API.dto.RegistroMatriculaRequest;
import sv.CCA.Asistencia_API.entity.Matricula;
import sv.CCA.Asistencia_API.service.MatriculaService;

@RestController
@RequestMapping("/api/matriculas")
public class MatriculaController {

    private final MatriculaService matriculaService;

    public MatriculaController(MatriculaService matriculaService) {
        this.matriculaService = matriculaService;
    }

    @GetMapping
    public List<MatriculaResponse> listar() {
        return matriculaService.listar().stream().map(this::convertirRespuesta).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<MatriculaResponse> buscarPorId(@PathVariable Long id) {
        Matricula matricula = matriculaService.buscarPorId(id);
        if (matricula == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(convertirRespuesta(matricula));
    }

    @PostMapping
    public ResponseEntity<MatriculaResponse> guardar(@Valid @RequestBody RegistroMatriculaRequest solicitud) {
        Matricula matricula = matriculaService.guardar(solicitud);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertirRespuesta(matricula));
    }

    private MatriculaResponse convertirRespuesta(Matricula matricula) {
        return new MatriculaResponse(
            matricula.getId(),
            matricula.getEstudiante().getId(),
            matricula.getEstudiante().getNombres(),
            matricula.getSeccion().getId(),
            matricula.getSeccion().getNombre(),
            matricula.getPeriodoEscolar().getId(),
            matricula.getFechaMatricula(),
            matricula.getEstado()
        );
    }
}