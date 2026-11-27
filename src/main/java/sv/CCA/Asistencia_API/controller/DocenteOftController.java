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

import sv.CCA.Asistencia_API.dto.DocenteOftResponse;
import sv.CCA.Asistencia_API.dto.RegistroDocenteOftRequest;
import sv.CCA.Asistencia_API.entity.DocenteOft;
import sv.CCA.Asistencia_API.service.DocenteOftService;

@RestController
@RequestMapping("/api/OfertaDocente")
public class DocenteOftController {

    private final DocenteOftService docenteOftService;

    public DocenteOftController(DocenteOftService docenteOftService) {
        this.docenteOftService = docenteOftService;
    }

    @GetMapping
    public List<DocenteOftResponse> listar() {
        return docenteOftService.listar().stream().map(this::convertirRespuesta).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<DocenteOftResponse> buscarPorId(@PathVariable Long id) {
        DocenteOft docenteOft = docenteOftService.buscarPorId(id);
        if (docenteOft == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(convertirRespuesta(docenteOft));
    }

    @PostMapping
    public ResponseEntity<DocenteOftResponse> guardar(@Valid @RequestBody RegistroDocenteOftRequest solicitud) {
        DocenteOft docenteOft = docenteOftService.guardar(solicitud);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertirRespuesta(docenteOft));
    }

    private DocenteOftResponse convertirRespuesta(DocenteOft docenteOft) {
        return new DocenteOftResponse(
            docenteOft.getId(),
            docenteOft.getUsuario().getId(),
            docenteOft.getUsuario().getNombres(),
            docenteOft.getOfertaAsg().getId(),
            docenteOft.getFechaAsig(),
            docenteOft.getActivo()
        );
    }
}
