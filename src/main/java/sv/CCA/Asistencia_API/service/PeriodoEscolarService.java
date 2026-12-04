package sv.CCA.Asistencia_API.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import sv.CCA.Asistencia_API.dto.RegistroPeriodoEscolarRequest;
import sv.CCA.Asistencia_API.entity.PeriodoEscolar;
import sv.CCA.Asistencia_API.repository.PeriodoEscolarRepository;

@Service
public class PeriodoEscolarService {

    private final PeriodoEscolarRepository periodoEscolarRepository;
    private final AuditoriaGeneralService auditoriaGeneralService;

    public PeriodoEscolarService(
        PeriodoEscolarRepository periodoEscolarRepository,
        AuditoriaGeneralService auditoriaGeneralService
    ) {
        this.periodoEscolarRepository = periodoEscolarRepository;
        this.auditoriaGeneralService = auditoriaGeneralService;
    }

    @Transactional(readOnly = true)
    public List<PeriodoEscolar> listar() {
        return periodoEscolarRepository.findAll();
    }

    @Transactional(readOnly = true)
    public PeriodoEscolar buscarPorId(Long id) {
        return periodoEscolarRepository.findById(id).orElse(null);
    }

    // Registrar un período escolar
    @Transactional
    public PeriodoEscolar guardar(RegistroPeriodoEscolarRequest solicitud) {

        String nombre = solicitud.nombre().trim();

        validarFechas(solicitud);

        if (periodoEscolarRepository.existsByNombreIgnoreCase(nombre)) {
            throw new IllegalArgumentException(
                "Ya existe un periodo escolar con ese nombre."
            );
        }

        PeriodoEscolar periodo = new PeriodoEscolar();

        periodo.setNombre(nombre);
        periodo.setFechaInicio(solicitud.fechaInicio());
        periodo.setFechaFin(solicitud.fechaFin());
        periodo.setActivo(true);

        PeriodoEscolar guardado = periodoEscolarRepository.save(periodo);

        registrarAuditoria(
            "CREAR",
            guardado,
            "Se creó el período escolar: " + guardado.getNombre()
        );

        return guardado;
    }

    // Actualizar un período escolar
    @Transactional
    public PeriodoEscolar actualizar(
        Long id,
        RegistroPeriodoEscolarRequest solicitud
    ) {

        PeriodoEscolar periodo = periodoEscolarRepository.findById(id)
            .orElse(null);

        if (periodo == null) {
            return null;
        }

        String nombreAnterior = periodo.getNombre();

        String nombre = solicitud.nombre().trim();

        validarFechas(solicitud);

        if (periodoEscolarRepository.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw new IllegalArgumentException(
                "Ya existe otro periodo escolar con ese nombre."
            );
        }

        periodo.setNombre(nombre);
        periodo.setFechaInicio(solicitud.fechaInicio());
        periodo.setFechaFin(solicitud.fechaFin());

        PeriodoEscolar guardado = periodoEscolarRepository.save(periodo);

        registrarAuditoria(
            "MODIFICAR",
            guardado,
            "Se modificó el período escolar. Nombre anterior: "
                + nombreAnterior + ". Nombre nuevo: " + guardado.getNombre()
        );

        return guardado;
    }

    // Desactivar un período escolar
    @Transactional
    public PeriodoEscolar desactivar(Long id) {

        PeriodoEscolar periodo = periodoEscolarRepository.findById(id)
            .orElse(null);

        if (periodo == null) {
            return null;
        }

        periodo.setActivo(false);

        PeriodoEscolar guardado = periodoEscolarRepository.save(periodo);

        registrarAuditoria(
            "DESACTIVAR",
            guardado,
            "Se desactivó el período escolar: " + guardado.getNombre()
        );

        return guardado;
    }

    // Activar un período escolar
    @Transactional
    public PeriodoEscolar activar(Long id) {

        PeriodoEscolar periodo = periodoEscolarRepository.findById(id)
            .orElse(null);

        if (periodo == null) {
            return null;
        }

        periodo.setActivo(true);

        PeriodoEscolar guardado = periodoEscolarRepository.save(periodo);

        registrarAuditoria(
            "ACTIVAR",
            guardado,
            "Se activó el período escolar: " + guardado.getNombre()
        );

        return guardado;
    }

    // Registrar acciones en la auditoría general
    private void registrarAuditoria(
        String accion,
        PeriodoEscolar periodo,
        String detalle
    ) {

        Authentication authentication =
            SecurityContextHolder.getContext().getAuthentication();

        auditoriaGeneralService.registrar(
            authentication,
            accion,
            "PERIODO_ESCOLAR",
            periodo.getId().toString(),
            detalle
        );
    }

    private void validarFechas(RegistroPeriodoEscolarRequest solicitud) {

        if (solicitud.fechaFin().isBefore(solicitud.fechaInicio())) {
            throw new IllegalArgumentException(
                "La fecha de fin no puede ser anterior a la fecha de inicio."
            );
        }
    }
}