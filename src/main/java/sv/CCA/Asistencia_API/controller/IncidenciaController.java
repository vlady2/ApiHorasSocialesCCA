package sv.CCA.Asistencia_API.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import sv.CCA.Asistencia_API.dto.IncidenciaResponse;
import sv.CCA.Asistencia_API.dto.RegistrarIncidenciaRequest;
import sv.CCA.Asistencia_API.dto.ActualizarDescripcionIncidenciaRequest;
import sv.CCA.Asistencia_API.dto.CambiarEstadoIncidenciaRequest;

import sv.CCA.Asistencia_API.entity.Incidencia;
import sv.CCA.Asistencia_API.service.IncidenciaService;

@RestController
@RequestMapping("/api/incidencias")
public class IncidenciaController {

    private final IncidenciaService incidenciaService;

    public IncidenciaController(IncidenciaService incidenciaService) {
        this.incidenciaService = incidenciaService;
    }

    // Consultar incidencias según el rol
    @GetMapping
    @PreAuthorize("hasAnyRole('DIRECTOR','SUBDIRECTOR','DOCENTE','SECRETARIA')")
    public ResponseEntity<List<IncidenciaResponse>> listar(
        Authentication authentication
    ) {

        List<IncidenciaResponse> respuesta =
            incidenciaService.listar(authentication)
                .stream()
                .map(this::convertirRespuesta)
                .toList();

        return ResponseEntity.ok(respuesta);
    }

    // Consultar una incidencia
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('DIRECTOR','SUBDIRECTOR','DOCENTE','SECRETARIA')")
    public ResponseEntity<IncidenciaResponse> buscarPorId(
        @PathVariable Long id,
        Authentication authentication
    ) {

        Incidencia incidencia =
            incidenciaService.buscarPorId(id, authentication);

        return ResponseEntity.ok(convertirRespuesta(incidencia));
    }

    // Registrar una incidencia
    @PostMapping
    @PreAuthorize("hasAnyRole('DIRECTOR','SUBDIRECTOR','DOCENTE')")
    public ResponseEntity<IncidenciaResponse> registrar(
        @Valid @RequestBody RegistrarIncidenciaRequest solicitud,
        Authentication authentication
    ) {

        Incidencia incidencia =
            incidenciaService.registrar(solicitud, authentication);

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(convertirRespuesta(incidencia));
    }

    // Modificar la descripción
    @PatchMapping("/{id}/descripcion")
    @PreAuthorize("hasAnyRole('DIRECTOR','SUBDIRECTOR')")
    public ResponseEntity<IncidenciaResponse> actualizarDescripcion(
        @PathVariable Long id,
        @Valid @RequestBody ActualizarDescripcionIncidenciaRequest solicitud,
        Authentication authentication
    ) {

        Incidencia incidencia =
            incidenciaService.actualizarDescripcion(
                id,
                solicitud,
                authentication
            );

        return ResponseEntity.ok(convertirRespuesta(incidencia));
    }

    // Cambiar estado
    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('DIRECTOR','SUBDIRECTOR')")
    public ResponseEntity<IncidenciaResponse> cambiarEstado(
        @PathVariable Long id,
        @Valid @RequestBody CambiarEstadoIncidenciaRequest solicitud,
        Authentication authentication
    ) {

        Incidencia incidencia =
            incidenciaService.cambiarEstado(
                id,
                solicitud,
                authentication
            );

        return ResponseEntity.ok(convertirRespuesta(incidencia));
    }

    private IncidenciaResponse convertirRespuesta(Incidencia incidencia) {

        return new IncidenciaResponse(
            incidencia.getId(),
            incidencia.getEstudiante().getId(),
            incidencia.getEstudiante().getNombres() + " "
                + incidencia.getEstudiante().getApellidos(),
            incidencia.getTipoIncidencia().getId(),
            incidencia.getTipoIncidencia().getNivelGravedad(),
            incidencia.getTipoIncidencia().getRequiereContactoUrgente(),
            incidencia.getSesion() != null
                ? incidencia.getSesion().getId() : null,
            incidencia.getSesion() != null
                ? incidencia.getSesion().getFecha() : null,
            incidencia.getRegistradoPor().getId(),
            incidencia.getRegistradoPor().getNombres() + " "
                + incidencia.getRegistradoPor().getApellidos(),
            incidencia.getDescripcion(),
            incidencia.getFechaIncidencia(),
            incidencia.getEstado()
        );
    }
}