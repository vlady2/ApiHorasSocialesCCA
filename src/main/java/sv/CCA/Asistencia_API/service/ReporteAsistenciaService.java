package sv.CCA.Asistencia_API.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import sv.CCA.Asistencia_API.dto.DetalleAsistenciaReporteResponse;
import sv.CCA.Asistencia_API.dto.ReporteAsistenciaResponse;
import sv.CCA.Asistencia_API.entity.Asistencia;
import sv.CCA.Asistencia_API.entity.Usuario;
import sv.CCA.Asistencia_API.repository.AsistenciaRepository;
import sv.CCA.Asistencia_API.repository.UsuarioRepository;

@Service
public class ReporteAsistenciaService {

    private final AsistenciaRepository asistenciaRepository;
    private final UsuarioRepository usuarioRepository;

    public ReporteAsistenciaService(
            AsistenciaRepository asistenciaRepository,
            UsuarioRepository usuarioRepository) {

        this.asistenciaRepository = asistenciaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public ReporteAsistenciaResponse generarReporte(
            LocalDate fechaInicio,
            LocalDate fechaFin,
            Long periodoId,
            Long seccionId,
            Long ofertaId,
            Long estudianteId,
            Authentication authentication) {

        if (fechaInicio != null && fechaFin != null
                && fechaInicio.isAfter(fechaFin)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La fecha inicial no puede ser posterior a la fecha final."
            );
        }

        Usuario usuario = usuarioRepository
                .findByCorreo(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Usuario no encontrado."
                ));

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new AccessDeniedException("El usuario está inactivo.");
        }

        String rol = usuario.getRol().getNombre();

        Long usuarioId = null;

        if ("DOCENTE".equals(rol)) {
            usuarioId = usuario.getId();

        } else if (!"DIRECTOR".equals(rol)
                && !"SUBDIRECTOR".equals(rol)) {

            throw new AccessDeniedException(
                    "No tienes permiso para consultar estos reportes."
            );
        }

        List<Asistencia> asistencias =
                asistenciaRepository.buscarParaReporte(
                        fechaInicio,
                        fechaFin,
                        periodoId,
                        seccionId,
                        ofertaId,
                        estudianteId,
                        usuarioId
                );

        return construirReporte(asistencias);
    }

    private ReporteAsistenciaResponse construirReporte(
            List<Asistencia> asistencias) {

        long presentes = contarEstado(asistencias, "PRESENTE");
        long ausentes = contarEstado(asistencias, "AUSENTE");
        long tardanzas = contarEstado(asistencias, "TARDANZA");
        long justificadas = contarEstado(asistencias, "JUSTIFICADA");

        long total = asistencias.size();

        long totalConsiderado = presentes + ausentes + tardanzas;

        double porcentaje = 0;

        if (totalConsiderado > 0) {
            porcentaje = Math.round(
                    ((double) (presentes + tardanzas)
                            / totalConsiderado) * 10000
            ) / 100.0;
        }

        List<DetalleAsistenciaReporteResponse> detalles =
                asistencias.stream()
                        .map(this::convertirDetalle)
                        .toList();

        ReporteAsistenciaResponse respuesta =
                new ReporteAsistenciaResponse();

        respuesta.setTotalRegistros(total);
        respuesta.setPresentes(presentes);
        respuesta.setAusentes(ausentes);
        respuesta.setTardanzas(tardanzas);
        respuesta.setJustificadas(justificadas);
        respuesta.setPorcentajeAsistencia(porcentaje);
        respuesta.setRegistros(detalles);

        return respuesta;
    }

    private long contarEstado(
            List<Asistencia> asistencias,
            String estado) {

        return asistencias.stream()
                .filter(a -> estado.equals(a.getEstado()))
                .count();
    }

    private DetalleAsistenciaReporteResponse convertirDetalle(
            Asistencia asistencia) {

        DetalleAsistenciaReporteResponse respuesta =
                new DetalleAsistenciaReporteResponse();

        respuesta.setAsistenciaId(asistencia.getId());

        respuesta.setEstudianteId(
                asistencia.getEstudiante().getId()
        );

        respuesta.setNie(
                asistencia.getEstudiante().getNie()
        );

        respuesta.setEstudiante(
                asistencia.getEstudiante().getNombres()
                        + " "
                        + asistencia.getEstudiante().getApellidos()
        );

        respuesta.setSesionId(
                asistencia.getSesion().getId()
        );

        respuesta.setFecha(
                asistencia.getSesion().getFecha()
        );

        respuesta.setHoraInicio(
                asistencia.getSesion().getHoraInicio()
        );

        respuesta.setHoraFin(
                asistencia.getSesion().getHoraFin()
        );

        respuesta.setSeccionId(
                asistencia.getSesion().getHorario()
                        .getSeccion().getId()
        );

        respuesta.setGrado(
                asistencia.getSesion().getHorario()
                        .getSeccion().getGrado()
        );

        respuesta.setSeccion(
                asistencia.getSesion().getHorario()
                        .getSeccion().getNombre()
        );

        respuesta.setPeriodoId(
                asistencia.getSesion().getHorario()
                        .getPeriodo().getId()
        );

        if (asistencia.getSesion().getHorario().getOferta() != null) {
            respuesta.setOfertaId(
                    asistencia.getSesion().getHorario()
                            .getOferta().getId()
            );
        }

        respuesta.setEstado(asistencia.getEstado());
        respuesta.setObservacion(asistencia.getObservacion());

        return respuesta;
    }
}