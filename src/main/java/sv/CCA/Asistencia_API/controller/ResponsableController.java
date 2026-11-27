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

import sv.CCA.Asistencia_API.dto.RegistroResponsableRequest;
import sv.CCA.Asistencia_API.dto.ResponsableResponse;
import sv.CCA.Asistencia_API.entity.Responsable;
import sv.CCA.Asistencia_API.service.ResponsableService;

@RestController
@RequestMapping("/api/responsables")
public class ResponsableController {

    private final ResponsableService responsableService;

    public ResponsableController(ResponsableService responsableService) {
        this.responsableService = responsableService;
    }

    @GetMapping
    public List<ResponsableResponse> listar() {
        return responsableService.listar().stream().map(this::convertirRespuesta).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponsableResponse> buscarPorId(@PathVariable Long id) {
        Responsable responsable = responsableService.buscarPorId(id);
        if (responsable == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(convertirRespuesta(responsable));
    }

    @PostMapping
    public ResponseEntity<ResponsableResponse> guardar(@Valid @RequestBody RegistroResponsableRequest solicitud) {
        Responsable responsable = responsableService.guardar(solicitud);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertirRespuesta(responsable));
    }

    private ResponsableResponse convertirRespuesta(Responsable responsable) {
        return new ResponsableResponse(
            responsable.getId(),
            responsable.getNombres(),
            responsable.getApellidos(),
            responsable.getParentesco(),
            responsable.getTelefono(),
            responsable.getCorreo(),
            Boolean.TRUE.equals(responsable.getActivo())
        );
    }
}