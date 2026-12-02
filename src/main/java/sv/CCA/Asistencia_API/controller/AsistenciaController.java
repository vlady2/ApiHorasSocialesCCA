package sv.CCA.Asistencia_API.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import sv.CCA.Asistencia_API.dto.AsistenciaResponse;
import sv.CCA.Asistencia_API.dto.RegistroAsistenciaRequest;
import sv.CCA.Asistencia_API.dto.ActualizarAsistenciaRequest;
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
    @PreAuthorize("hasAnyRole('DIRECTOR','SUBDIRECTOR')")
    public ResponseEntity<List<AsistenciaResponse>> listar() {

        List<AsistenciaResponse> respuesta = asistenciaService.listar()
            .stream()
            .map(this::convertirRespuesta)
            .toList();

        return ResponseEntity.ok(respuesta);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('DIRECTOR','SUBDIRECTOR','DOCENTE')")
    public ResponseEntity<AsistenciaResponse> buscarPorId(
        @PathVariable Long id,
        Authentication authentication
    ) {

        Asistencia asistencia = asistenciaService.buscarPorId(
            id,
            authentication
        );

        return ResponseEntity.ok(convertirRespuesta(asistencia));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('DIRECTOR','SUBDIRECTOR','DOCENTE')")
    public ResponseEntity<AsistenciaResponse> guardar(
        @Valid @RequestBody RegistroAsistenciaRequest solicitud,
        Authentication authentication
    ) {

        Asistencia asistencia = asistenciaService.guardar(
            solicitud,
            authentication
        );

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(convertirRespuesta(asistencia));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('DIRECTOR','SUBDIRECTOR','DOCENTE')")
    public ResponseEntity<AsistenciaResponse> actualizar(
        @PathVariable Long id,
        @Valid @RequestBody ActualizarAsistenciaRequest solicitud,
        Authentication authentication
    ) {

        Asistencia asistencia = asistenciaService.actualizar(
            id,
            solicitud,
            authentication
        );

        return ResponseEntity.ok(convertirRespuesta(asistencia));
    }

    private AsistenciaResponse convertirRespuesta(Asistencia asistencia) {

        return new AsistenciaResponse(
            asistencia.getId(),
            asistencia.getSesion().getId(),
            asistencia.getEstudiante().getId(),
            asistencia.getEstudiante().getNombres() + " "
                + asistencia.getEstudiante().getApellidos(),
            asistencia.getEstado(),
            asistencia.getObservacion(),
            asistencia.getUsuarioRegistra().getId(),
            asistencia.getUsuarioRegistra().getNombres() + " "
                + asistencia.getUsuarioRegistra().getApellidos(),
            asistencia.getRegistradoEn(),
            asistencia.getActualizadoEn()
        );
    }
    @GetMapping("/sesion/{sesionId}")
    @PreAuthorize("hasAnyRole('DIRECTOR','SUBDIRECTOR','DOCENTE')")
    public ResponseEntity<List<AsistenciaResponse>> listarPorSesion(
        @PathVariable Long sesionId,
        Authentication authentication
    ) {

        List<AsistenciaResponse> respuesta =
            asistenciaService.listarPorSesion(sesionId, authentication)
                .stream()
                .map(this::convertirRespuesta)
                .toList();

        return ResponseEntity.ok(respuesta);
    }
}