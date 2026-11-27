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

import sv.CCA.Asistencia_API.dto.IncidenciaResponse;
import sv.CCA.Asistencia_API.dto.RegistroIncidenciaRequest;
import sv.CCA.Asistencia_API.entity.Incidencia;
import sv.CCA.Asistencia_API.service.IncidenciaService;

@RestController
@RequestMapping("/api/incidencias")
public class IncidenciaController {

    private final IncidenciaService incidenciaService;

    public IncidenciaController(IncidenciaService incidenciaService) {
        this.incidenciaService = incidenciaService;
    }

    @GetMapping
    public List<IncidenciaResponse> listar() {
        return incidenciaService.listar().stream().map(this::convertirRespuesta).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<IncidenciaResponse> buscarPorId(@PathVariable Long id) {
        Incidencia incidencia = incidenciaService.buscarPorId(id);
        if (incidencia == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(convertirRespuesta(incidencia));
    }

    @PostMapping
    public ResponseEntity<IncidenciaResponse> guardar(@Valid @RequestBody RegistroIncidenciaRequest solicitud) {
        Incidencia incidencia = incidenciaService.guardar(solicitud);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertirRespuesta(incidencia));
    }

    private IncidenciaResponse convertirRespuesta(Incidencia incidencia) {
        return new IncidenciaResponse(
            incidencia.getId(),
            incidencia.getEstudiante().getId(),
            incidencia.getEstudiante().getNombres(),
            incidencia.getTipIncidencia().getId(),
            incidencia.getTipIncidencia().getNivelGravedad(),
            incidencia.getSesionClase().getId(),
            incidencia.getUsuarioRegistra().getId(),
            incidencia.getUsuarioRegistra().getNombreCompleto(),
            incidencia.getDescripcion(),
            incidencia.getFechaIncidencia(),
            incidencia.getEstado()
        );
    }
}