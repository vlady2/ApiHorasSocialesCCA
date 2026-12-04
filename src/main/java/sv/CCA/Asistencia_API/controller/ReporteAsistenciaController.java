package sv.CCA.Asistencia_API.controller;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import sv.CCA.Asistencia_API.dto.ReporteAsistenciaResponse;
import sv.CCA.Asistencia_API.service.ReporteAsistenciaService;

@RestController
@RequestMapping("/api/reportes/asistencia")
public class ReporteAsistenciaController {

    private final ReporteAsistenciaService reporteService;

    public ReporteAsistenciaController(
            ReporteAsistenciaService reporteService) {

        this.reporteService = reporteService;
    }

    // Reporte general con filtros opcionales
    @GetMapping
    @PreAuthorize("hasAnyRole('DIRECTOR','SUBDIRECTOR','DOCENTE')")
    public ResponseEntity<ReporteAsistenciaResponse> generarReporte(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaInicio,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaFin,

            @RequestParam(required = false) Long periodoId,
            @RequestParam(required = false) Long seccionId,
            @RequestParam(required = false) Long ofertaId,

            Authentication authentication) {

        return ResponseEntity.ok(
                reporteService.generarReporte(
                        fechaInicio,
                        fechaFin,
                        periodoId,
                        seccionId,
                        ofertaId,
                        null,
                        authentication
                )
        );
    }

    // Historial de asistencia de un estudiante
    @GetMapping("/estudiante/{estudianteId}")
    @PreAuthorize("hasAnyRole('DIRECTOR','SUBDIRECTOR','DOCENTE')")
    public ResponseEntity<ReporteAsistenciaResponse> historialEstudiante(
            @PathVariable Long estudianteId,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaInicio,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaFin,

            @RequestParam(required = false) Long periodoId,

            Authentication authentication) {

        return ResponseEntity.ok(
                reporteService.generarReporte(
                        fechaInicio,
                        fechaFin,
                        periodoId,
                        null,
                        null,
                        estudianteId,
                        authentication
                )
        );
    }

    // Reporte de una sección
    @GetMapping("/seccion/{seccionId}")
    @PreAuthorize("hasAnyRole('DIRECTOR','SUBDIRECTOR','DOCENTE')")
    public ResponseEntity<ReporteAsistenciaResponse> reporteSeccion(
            @PathVariable Long seccionId,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaInicio,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaFin,

            @RequestParam(required = false) Long periodoId,

            Authentication authentication) {

        return ResponseEntity.ok(
                reporteService.generarReporte(
                        fechaInicio,
                        fechaFin,
                        periodoId,
                        seccionId,
                        null,
                        null,
                        authentication
                )
        );
    }
}