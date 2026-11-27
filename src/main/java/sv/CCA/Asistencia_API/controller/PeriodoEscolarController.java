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

import sv.CCA.Asistencia_API.dto.RegistroPeriodoEscolarRequest;
import sv.CCA.Asistencia_API.dto.PeriodoEscolarResponse;
import sv.CCA.Asistencia_API.entity.PeriodoEscolar;
import sv.CCA.Asistencia_API.service.PeriodoEscolarService;

@RestController
@RequestMapping("/api/periodosEscolar")
public class PeriodoEscolarController {

    private final PeriodoEscolarService periodoEscolarService;

    public PeriodoEscolarController(PeriodoEscolarService periodoEscolarService) {
        this.periodoEscolarService = periodoEscolarService;
    }

    @GetMapping
    public List<PeriodoEscolarResponse> listar() {
        return periodoEscolarService.listar().stream().map(this::convertirRespuesta).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<PeriodoEscolarResponse> buscarPorId(@PathVariable Long id) {
        PeriodoEscolar periodoEscolar = periodoEscolarService.buscarPorId(id);
        if (periodoEscolar == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(convertirRespuesta(periodoEscolar));
    }

    @PostMapping
    public ResponseEntity<PeriodoEscolarResponse> guardar(@Valid @RequestBody RegistroPeriodoEscolarRequest solicitud) {
        PeriodoEscolar periodoEscolar = periodoEscolarService.guardar(solicitud);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertirRespuesta(periodoEscolar));
    }

    private PeriodoEscolarResponse convertirRespuesta(PeriodoEscolar periodoEscolar) {
        return new PeriodoEscolarResponse(
            periodoEscolar.getId(),
            periodoEscolar.getFechaInicio(),
            periodoEscolar.getFechaFin(),
            Boolean.TRUE.equals(periodoEscolar.getActivo()),
            periodoEscolar.getCreadoEn()
        );
    }
}
