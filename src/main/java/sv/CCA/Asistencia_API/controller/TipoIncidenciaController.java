/*Obsoleta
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

import sv.CCA.Asistencia_API.dto.RegistroTipoIncidenciaRequest;
import sv.CCA.Asistencia_API.dto.TipoIncidenciaResponse;
import sv.CCA.Asistencia_API.entity.TipoIncidencia;
import sv.CCA.Asistencia_API.service.TipoIncidenciaService;

@RestController
@RequestMapping("/api/tiposIncidencias")
public class TipoIncidenciaController {

    private final TipoIncidenciaService tipoIncidenciaService;

    public TipoIncidenciaController(TipoIncidenciaService tipoIncidenciaService) {
        this.tipoIncidenciaService = tipoIncidenciaService;
    }

    @GetMapping
    public List<TipoIncidenciaResponse> listar() {
        return tipoIncidenciaService.listar().stream().map(this::convertirRespuesta).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<TipoIncidenciaResponse> buscarPorId(@PathVariable Long id) {
        TipoIncidencia tipoIncidencia = tipoIncidenciaService.buscarPorId(id);
        if (tipoIncidencia == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(convertirRespuesta(tipoIncidencia));
    }

    @PostMapping
    public ResponseEntity<TipoIncidenciaResponse> guardar(@Valid @RequestBody RegistroTipoIncidenciaRequest solicitud) {
        TipoIncidencia tipoIncidencia = tipoIncidenciaService.guardar(solicitud);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertirRespuesta(tipoIncidencia));
    }

    private TipoIncidenciaResponse convertirRespuesta(TipoIncidencia tipoIncidencia) {
        return new TipoIncidenciaResponse(
            tipoIncidencia.getId(),
            tipoIncidencia.getNivelGravedad(),
            Boolean.TRUE.equals(tipoIncidencia.getRequiereContactoUrgente())
        );
    }
}*/