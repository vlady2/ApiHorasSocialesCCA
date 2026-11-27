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
        PeriodoEscolar pPeriodo = new PeriodoEscolar();
        pPeriodo.setFechaInicio(solicitud.fechaInicio());
        pPeriodo.setFechaFin(solicitud.fechaFin());
        pPeriodo.setActivo(true);
        pPeriodo.setCreadoEn(solicitud.creadoEn());

        return periodoEscolarRepository.save(pPeriodo);
    }
}
