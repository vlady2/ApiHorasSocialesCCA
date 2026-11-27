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

import sv.CCA.Asistencia_API.dto.AsignacionSecResponse;
import sv.CCA.Asistencia_API.dto.RegistroAsignacionSecRequest;
import sv.CCA.Asistencia_API.entity.AsignacionSec;
import sv.CCA.Asistencia_API.service.AsignacionSecService;

@RestController
@RequestMapping("/api/AsignacionSeccion")
public class AsignacionSecController {

    private final AsignacionSecService asignacionSecService;

    public AsignacionSecController(AsignacionSecService asignacionSecService) {
        this.asignacionSecService = asignacionSecService;
    }

    @GetMapping
    public List<AsignacionSecResponse> listar() {
        return asignacionSecService.listar().stream().map(this::convertirRespuesta).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<AsignacionSecResponse> buscarPorId(@PathVariable Long id) {
        AsignacionSec asignacionSec = asignacionSecService.buscarPorId(id);
        if (asignacionSec == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(convertirRespuesta(asignacionSec));
    }

    @PostMapping
    public ResponseEntity<AsignacionSecResponse> guardar(@Valid @RequestBody RegistroAsignacionSecRequest solicitud) {
        AsignacionSec asignacionSec = asignacionSecService.guardar(solicitud);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertirRespuesta(asignacionSec));
    }

    private AsignacionSecResponse convertirRespuesta(AsignacionSec asignacionSec) {
        return new AsignacionSecResponse(
            asignacionSec.getId(),
            asignacionSec.getUsuario().getId(),
            asignacionSec.getUsuario().getNombreCompleto(),
            asignacionSec.getSeccion().getId(),
            asignacionSec.getSeccion().getNombre(),
            asignacionSec.getPEscolar().getId(),
            asignacionSec.getFechaAsg(),
            asignacionSec.getActivo()
        );
    }
}