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

import sv.CCA.Asistencia_API.dto.HorarioClaseResponse;
import sv.CCA.Asistencia_API.dto.RegistroHorarioClaseRequest;
import sv.CCA.Asistencia_API.entity.HorarioClase;
import sv.CCA.Asistencia_API.service.HorarioClaseService;

@RestController
@RequestMapping("/api/horariosClases")
public class HorarioClaseController {

    private final HorarioClaseService horarioClaseService;

    public HorarioClaseController(HorarioClaseService horarioClaseService) {
        this.horarioClaseService = horarioClaseService;
    }

    @GetMapping
    public List<HorarioClaseResponse> listar() {
        return horarioClaseService.listar().stream().map(this::convertirRespuesta).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<HorarioClaseResponse> buscarPorId(@PathVariable Long id) {
        HorarioClase hClase = horarioClaseService.buscarPorId(id);
        if (hClase == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(convertirRespuesta(hClase));
    }

    @PostMapping
    public ResponseEntity<HorarioClaseResponse> guardar(@Valid @RequestBody RegistroHorarioClaseRequest solicitud) {
        HorarioClase hClase = horarioClaseService.guardar(solicitud);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertirRespuesta(hClase));
    }

    private HorarioClaseResponse convertirRespuesta(HorarioClase hClase) {
        return new HorarioClaseResponse(
            hClase.getId(),
            hClase.getSeccion().getId(),
            hClase.getSeccion().getNombre(),
            hClase.getPeriodoEscolar().getId(),
            hClase.getPeriodoEscolar().getFechaInicio(),
            hClase.getOfertaAsg().getId(),
            hClase.getTipoSesion(),
            hClase.getDiaSemana(),
            hClase.getHoraInicio(),
            hClase.getHoraFin(),
            hClase.getActivo()
        );
    }
}