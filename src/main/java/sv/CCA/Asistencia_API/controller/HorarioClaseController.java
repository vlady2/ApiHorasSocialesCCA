package sv.CCA.Asistencia_API.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import sv.CCA.Asistencia_API.dto.*;
import sv.CCA.Asistencia_API.entity.HorarioClase;
import sv.CCA.Asistencia_API.service.HorarioClaseService;

@RestController
@RequestMapping("/api/horariosClase")
public class HorarioClaseController {

    private final HorarioClaseService horarioService;

    public HorarioClaseController(HorarioClaseService horarioService) {
        this.horarioService = horarioService;
    }

    // Listar horarios
    @GetMapping
    @PreAuthorize("hasAnyRole('DIRECTOR', 'SUBDIRECTOR', 'DOCENTE')")
    public ResponseEntity<List<HorarioClaseResponse>> listar() {

        List<HorarioClaseResponse> respuesta = horarioService.listar()
            .stream()
            .map(this::convertirRespuesta)
            .toList();

        return ResponseEntity.ok(respuesta);
    }

    // Buscar horario por ID
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('DIRECTOR', 'SUBDIRECTOR', 'DOCENTE')")
    public ResponseEntity<HorarioClaseResponse> buscarPorId(
            @PathVariable Long id) {

        HorarioClase horario = horarioService.buscarPorId(id);

        if (horario == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertirRespuesta(horario));
    }

    // Registrar horario
    @PostMapping
    @PreAuthorize("hasAnyRole('DIRECTOR', 'SUBDIRECTOR')")
    public ResponseEntity<HorarioClaseResponse> guardar(
            @Valid @RequestBody RegistroHorarioClaseRequest solicitud) {

        HorarioClase horario = horarioService.guardar(solicitud);

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(convertirRespuesta(horario));
    }

    // Actualizar horario
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('DIRECTOR', 'SUBDIRECTOR')")
    public ResponseEntity<HorarioClaseResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody RegistroHorarioClaseRequest solicitud) {

        HorarioClase horario = horarioService.actualizar(id, solicitud);

        if (horario == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertirRespuesta(horario));
    }

    // Desactivar horario
    @PatchMapping("/{id}/desactivar")
    @PreAuthorize("hasAnyRole('DIRECTOR', 'SUBDIRECTOR')")
    public ResponseEntity<HorarioClaseResponse> desactivar(
            @PathVariable Long id) {

        HorarioClase horario = horarioService.desactivar(id);

        if (horario == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertirRespuesta(horario));
    }

    // Activar horario
    @PatchMapping("/{id}/activar")
    @PreAuthorize("hasAnyRole('DIRECTOR', 'SUBDIRECTOR')")
    public ResponseEntity<HorarioClaseResponse> activar(
            @PathVariable Long id) {

        HorarioClase horario = horarioService.activar(id);

        if (horario == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertirRespuesta(horario));
    }

    // Convertir entidad a DTO de respuesta
    private HorarioClaseResponse convertirRespuesta(HorarioClase horario) {

        Long ofertaId = null;
        String asignatura = null;

        if (horario.getOferta() != null) {
            ofertaId = horario.getOferta().getId();
            asignatura = horario.getOferta().getAsignatura().getNombre();
        }

        return new HorarioClaseResponse(
            horario.getId(),
            horario.getSeccion().getId(),
            horario.getSeccion().getNombre(),
            horario.getPeriodo().getId(),
            horario.getPeriodo().getNombre(),
            ofertaId,
            asignatura,
            horario.getTipoSesion(),
            horario.getDiaSemana(),
            horario.getHoraInicio(),
            horario.getHoraFin(),
            Boolean.TRUE.equals(horario.getActivo())
        );
    }
}