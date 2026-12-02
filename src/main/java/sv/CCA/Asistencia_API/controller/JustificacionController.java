package sv.CCA.Asistencia_API.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import sv.CCA.Asistencia_API.dto.JustificacionResponse;
import sv.CCA.Asistencia_API.dto.RegistrarJustificacionRequest;
import sv.CCA.Asistencia_API.dto.ResolverJustificacionRequest;
import sv.CCA.Asistencia_API.entity.Justificacion;
import sv.CCA.Asistencia_API.service.JustificacionService;

@RestController
@RequestMapping("/api/justificacionesAsistencia")
public class JustificacionController {

    private final JustificacionService justificacionService;

    public JustificacionController(
        JustificacionService justificacionService
    ) {
        this.justificacionService = justificacionService;
    }

    // Registrar una justificación
    @PostMapping
    @PreAuthorize("hasRole('SECRETARIA')")
    public ResponseEntity<JustificacionResponse> registrar(
        @Valid @RequestBody RegistrarJustificacionRequest solicitud,
        Authentication authentication
    ) {

        Justificacion justificacion =
            justificacionService.registrar(solicitud, authentication);

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(convertirRespuesta(justificacion));
    }

    // Consultar todas las justificaciones
    @GetMapping
    @PreAuthorize("hasAnyRole('DIRECTOR','SUBDIRECTOR')")
    public ResponseEntity<List<JustificacionResponse>> listarTodas(
        Authentication authentication
    ) {

        List<JustificacionResponse> respuesta =
            justificacionService.listarTodas(authentication)
                .stream()
                .map(this::convertirRespuesta)
                .toList();

        return ResponseEntity.ok(respuesta);
    }

    // Consultar las gestiones propias de SECRETARIA
    @GetMapping("/mis-gestiones")
    @PreAuthorize("hasRole('SECRETARIA')")
    public ResponseEntity<List<JustificacionResponse>> listarMisGestiones(
        Authentication authentication
    ) {

        List<JustificacionResponse> respuesta =
            justificacionService.listarMisGestiones(authentication)
                .stream()
                .map(this::convertirRespuesta)
                .toList();

        return ResponseEntity.ok(respuesta);
    }

    // Consultar una justificación por ID
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('DIRECTOR','SUBDIRECTOR','SECRETARIA')")
    public ResponseEntity<JustificacionResponse> buscarPorId(
        @PathVariable Long id,
        Authentication authentication
    ) {

        Justificacion justificacion =
            justificacionService.buscarPorId(id, authentication);

        return ResponseEntity.ok(convertirRespuesta(justificacion));
    }

    // Aprobar una justificación
    @PatchMapping("/{id}/aprobar")
    @PreAuthorize("hasAnyRole('DIRECTOR','SUBDIRECTOR')")
    public ResponseEntity<JustificacionResponse> aprobar(
        @PathVariable Long id,
        @Valid @RequestBody ResolverJustificacionRequest solicitud,
        Authentication authentication
    ) {

        Justificacion justificacion =
            justificacionService.aprobar(id, solicitud, authentication);

        return ResponseEntity.ok(convertirRespuesta(justificacion));
    }

    // Rechazar una justificación
    @PatchMapping("/{id}/rechazar")
    @PreAuthorize("hasAnyRole('DIRECTOR','SUBDIRECTOR')")
    public ResponseEntity<JustificacionResponse> rechazar(
        @PathVariable Long id,
        @Valid @RequestBody ResolverJustificacionRequest solicitud,
        Authentication authentication
    ) {

        Justificacion justificacion =
            justificacionService.rechazar(id, solicitud, authentication);

        return ResponseEntity.ok(convertirRespuesta(justificacion));
    }

    private JustificacionResponse convertirRespuesta(
        Justificacion justificacion
    ) {

        return new JustificacionResponse(
            justificacion.getId(),
            justificacion.getAsistencia().getId(),
            justificacion.getEstudiante().getId(),
            justificacion.getEstudiante().getNombres() + " "
                + justificacion.getEstudiante().getApellidos(),
            justificacion.getDescripcion(),
            justificacion.getDocumentoUrl(),
            justificacion.getEstado(),
            justificacion.getRegistradoPor().getId(),
            justificacion.getRegistradoPor().getNombres() + " "
                + justificacion.getRegistradoPor().getApellidos(),
            justificacion.getRevisadoPor() != null
                ? justificacion.getRevisadoPor().getId() : null,
            justificacion.getRevisadoPor() != null
                ? justificacion.getRevisadoPor().getNombres() + " "
                    + justificacion.getRevisadoPor().getApellidos()
                : null,
            justificacion.getFechaSolicitud(),
            justificacion.getFechaRevision(),
            justificacion.getObservacionRevision()
        );
    }
}