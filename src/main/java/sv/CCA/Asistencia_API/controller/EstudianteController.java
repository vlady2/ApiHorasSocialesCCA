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

import sv.CCA.Asistencia_API.dto.EstudianteResponse;
import sv.CCA.Asistencia_API.dto.RegistroEstudianteRequest;
import sv.CCA.Asistencia_API.entity.Estudiante;
import sv.CCA.Asistencia_API.service.EstudianteService;

@RestController
@RequestMapping("/api/estudiantes")
public class EstudianteController {

    private final EstudianteService estudianteService;

    public EstudianteController(EstudianteService estudianteService) {
        this.estudianteService = estudianteService;
    }

    @GetMapping
    public List<EstudianteResponse> listar() {
        return estudianteService.listar().stream().map(this::convertirRespuesta).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<EstudianteResponse> buscarPorId(@PathVariable Long id) {
        Estudiante estudiante = estudianteService.buscarPorId(id);
        if (estudiante == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(convertirRespuesta(estudiante));
    }

    @PostMapping
    public ResponseEntity<EstudianteResponse> guardar(@Valid @RequestBody RegistroEstudianteRequest solicitud) {
        Estudiante estudiante = estudianteService.guardar(solicitud);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertirRespuesta(estudiante));
    }

    private EstudianteResponse convertirRespuesta(Estudiante estudiante) {
        return new EstudianteResponse(
            estudiante.getId(),
            estudiante.getResponsable().getId(),
            estudiante.getResponsable().getNombres(),
            estudiante.getNie(),
            estudiante.getNombres(),
            estudiante.getApellidos(),
            estudiante.getFechaNacimiento(),
            estudiante.getSexo(),
            Boolean.TRUE.equals(estudiante.getActivo())
        );
    }
}
