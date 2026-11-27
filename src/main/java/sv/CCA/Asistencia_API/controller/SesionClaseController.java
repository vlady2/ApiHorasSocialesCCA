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

import sv.CCA.Asistencia_API.dto.RegistroSesionClaseRequest;
import sv.CCA.Asistencia_API.dto.SesionClaseResponse;
import sv.CCA.Asistencia_API.entity.SesionClase;
import sv.CCA.Asistencia_API.service.SesionClaseService;

@RestController
@RequestMapping("/api/sesionesclase")
public class SesionClaseController {

    private final SesionClaseService sesionClaseService;

    public SesionClaseController(SesionClaseService seccionService) {
        this.sesionClaseService = seccionService;
    }

    @GetMapping
    public List<SesionClaseResponse> listar() {
        return sesionClaseService.listar().stream().map(this::convertirRespuesta).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<SesionClaseResponse> buscarPorId(@PathVariable Long id) {
        SesionClase sesionClase = sesionClaseService.buscarPorId(id);
        if (sesionClase == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(convertirRespuesta(sesionClase));
    }

    @PostMapping
    public ResponseEntity<SesionClaseResponse> guardar(@Valid @RequestBody RegistroSesionClaseRequest solicitud) {
        SesionClase sesionClase = sesionClaseService.guardar(solicitud);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertirRespuesta(sesionClase));
    }

    private SesionClaseResponse convertirRespuesta(SesionClase sesionClase) {
        return new SesionClaseResponse(
            sesionClase.getId(),
            sesionClase.getHorarioClase().getId(),
            sesionClase.getFecha(),
            sesionClase.getHoraInicio(),
            sesionClase.getHoraFin(),
            sesionClase.getEstado(),
            sesionClase.getCreadoEn()
        );
    }
}