package sv.CCA.Asistencia_API.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import sv.CCA.Asistencia_API.dto.AuditoriaGeneralResponse;
import sv.CCA.Asistencia_API.service.AuditoriaGeneralService;

@RestController
@RequestMapping("/api/auditoria")
public class AuditoriaGeneralController {

    private final AuditoriaGeneralService auditoriaService;

    public AuditoriaGeneralController(
            AuditoriaGeneralService auditoriaService) {

        this.auditoriaService = auditoriaService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('DIRECTOR','SUBDIRECTOR')")
    public ResponseEntity<List<AuditoriaGeneralResponse>> listar(

            @RequestParam(required = false) Long usuarioId,

            @RequestParam(required = false) String accion,

            @RequestParam(required = false) String entidad,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime fechaInicio,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime fechaFin) {

        return ResponseEntity.ok(
                auditoriaService.listar(
                        usuarioId,
                        accion,
                        entidad,
                        fechaInicio,
                        fechaFin
                )
        );
    }
}