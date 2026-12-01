
package sv.CCA.Asistencia_API.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sv.CCA.Asistencia_API.dto.RegistroPeriodoEscolarRequest;
import sv.CCA.Asistencia_API.entity.PeriodoEscolar;
import sv.CCA.Asistencia_API.repository.PeriodoEscolarRepository;

@Service
public class PeriodoEscolarService {

    private final PeriodoEscolarRepository periodoEscolarRepository;

    public PeriodoEscolarService(PeriodoEscolarRepository periodoEscolarRepository) {
        this.periodoEscolarRepository = periodoEscolarRepository;
    }

    @Transactional(readOnly = true)
    public List<PeriodoEscolar> listar() {
        return periodoEscolarRepository.findAll();
    }

    @Transactional(readOnly = true)
    public PeriodoEscolar buscarPorId(Long id) {
        return periodoEscolarRepository.findById(id).orElse(null);
    }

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

        return periodoEscolarRepository.save(periodo);
    }

    @Transactional
    public PeriodoEscolar actualizar(Long id, RegistroPeriodoEscolarRequest solicitud) {

        PeriodoEscolar periodo = periodoEscolarRepository.findById(id)
                .orElse(null);

        if (periodo == null) {
            return null;
        }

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

        return periodoEscolarRepository.save(periodo);
    }

    @Transactional
    public PeriodoEscolar desactivar(Long id) {

        PeriodoEscolar periodo = periodoEscolarRepository.findById(id)
                .orElse(null);

        if (periodo == null) {
            return null;
        }

        periodo.setActivo(false);

        return periodoEscolarRepository.save(periodo);
    }

    @Transactional
    public PeriodoEscolar activar(Long id) {

        PeriodoEscolar periodo = periodoEscolarRepository.findById(id)
                .orElse(null);

        if (periodo == null) {
            return null;
        }

        periodo.setActivo(true);

        return periodoEscolarRepository.save(periodo);
    }

    private void validarFechas(RegistroPeriodoEscolarRequest solicitud) {

        if (solicitud.fechaFin().isBefore(solicitud.fechaInicio())) {
            throw new IllegalArgumentException(
                "La fecha de fin no puede ser anterior a la fecha de inicio."
            );
        }
    }
}