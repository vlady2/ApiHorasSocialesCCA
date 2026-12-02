package sv.CCA.Asistencia_API.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import sv.CCA.Asistencia_API.dto.ActualizarEstadoSesionRequest;
import sv.CCA.Asistencia_API.dto.RegistroSesionClaseRequest;
import sv.CCA.Asistencia_API.dto.SesionClaseResponse;
import sv.CCA.Asistencia_API.entity.HorarioClase;
import sv.CCA.Asistencia_API.entity.SesionClase;
import sv.CCA.Asistencia_API.service.SesionClaseService;

@RestController
@RequestMapping("/api/sesionesClase")
public class SesionClaseController {

    private final SesionClaseService sesionService;

    public SesionClaseController(SesionClaseService sesionService) {
        this.sesionService = sesionService;
    }

    @GetMapping
    public ResponseEntity<List<SesionClaseResponse>> listar() {

        List<SesionClaseResponse> respuesta = sesionService.listar()
            .stream()
            .map(this::convertirRespuesta)
            .toList();

        return ResponseEntity.ok(respuesta);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SesionClaseResponse> buscarPorId(
        @PathVariable Long id
    ) {

        SesionClase sesion = sesionService.buscarPorId(id);

        return ResponseEntity.ok(convertirRespuesta(sesion));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('DIRECTOR','SUBDIRECTOR')")
    public ResponseEntity<SesionClaseResponse> guardar(
        @Valid @RequestBody RegistroSesionClaseRequest solicitud
    ) {

        SesionClase sesion = sesionService.guardar(solicitud);

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(convertirRespuesta(sesion));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('DIRECTOR','SUBDIRECTOR')")
    public ResponseEntity<SesionClaseResponse> actualizar(
        @PathVariable Long id,
        @Valid @RequestBody RegistroSesionClaseRequest solicitud
    ) {

        SesionClase sesion = sesionService.actualizar(id, solicitud);

        return ResponseEntity.ok(convertirRespuesta(sesion));
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('DIRECTOR','SUBDIRECTOR')")
    public ResponseEntity<SesionClaseResponse> actualizarEstado(
        @PathVariable Long id,
        @Valid @RequestBody ActualizarEstadoSesionRequest solicitud
    ) {

        SesionClase sesion = sesionService.actualizarEstado(
            id,
            solicitud.getEstado()
        );

        return ResponseEntity.ok(convertirRespuesta(sesion));
    }

    private SesionClaseResponse convertirRespuesta(SesionClase sesion) {

        SesionClaseResponse respuesta = new SesionClaseResponse();

        HorarioClase horario = sesion.getHorario();

        respuesta.setId(sesion.getId());
        respuesta.setHorarioId(horario.getId());
        respuesta.setFecha(sesion.getFecha());
        respuesta.setHoraInicio(sesion.getHoraInicio());
        respuesta.setHoraFin(sesion.getHoraFin());
        respuesta.setEstado(sesion.getEstado());
        respuesta.setCreadaEn(sesion.getCreadaEn());

        respuesta.setSeccionId(horario.getSeccion().getId());
        respuesta.setPeriodoId(horario.getPeriodo().getId());
        respuesta.setTipoSesion(horario.getTipoSesion());
        respuesta.setDiaSemana(horario.getDiaSemana());

        if (horario.getOferta() != null
            && horario.getOferta().getAsignatura() != null) {

            respuesta.setAsignatura(
                horario.getOferta().getAsignatura().getNombre()
            );
        }

        return respuesta;
    }
}