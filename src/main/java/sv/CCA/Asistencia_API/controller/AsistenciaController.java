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

import sv.CCA.Asistencia_API.dto.AsistenciaResponse;
import sv.CCA.Asistencia_API.dto.RegistroAsistenciaRequest;
import sv.CCA.Asistencia_API.entity.Asistencia;
import sv.CCA.Asistencia_API.service.AsistenciaService;

@RestController
@RequestMapping("/api/asistencias")
public class AsistenciaController {

    private final AsistenciaService asistenciaService;

    public AsistenciaController(AsistenciaService asistenciaService) {
        this.asistenciaService = asistenciaService;
    }

    @GetMapping
    public List<AsistenciaResponse> listar() {
        return asistenciaService.listar().stream().map(this::convertirRespuesta).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<AsistenciaResponse> buscarPorId(@PathVariable Long id) {
        Asistencia asistencia = asistenciaService.buscarPorId(id);
        if (asistencia == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(convertirRespuesta(asistencia));
    }

    @PostMapping
    public ResponseEntity<AsistenciaResponse> guardar(@Valid @RequestBody RegistroAsistenciaRequest solicitud) {
        Asistencia asistencia = asistenciaService.guardar(solicitud);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertirRespuesta(asistencia));
    }

    private AsistenciaResponse convertirRespuesta(Asistencia asistencia) {
        return new AsistenciaResponse(
            asistencia.getId(),
            asistencia.getSesion().getId(),
            asistencia.getEstudiante().getId(),
            asistencia.getEstudiante().getNombres(),
            asistencia.getEstado(),
            asistencia.getObservacion(),
            asistencia.getUsuarioRegistra().getId(),
            asistencia.getUsuarioRegistra().getNombreCompleto(),
            asistencia.getRegistradoEn(),
            asistencia.getActualizadoEn()
        );
    }
}