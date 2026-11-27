package sv.CCA.Asistencia_API.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sv.CCA.Asistencia_API.dto.RegistroSesionClaseRequest;
import sv.CCA.Asistencia_API.entity.HorarioClase;
import sv.CCA.Asistencia_API.entity.SesionClase;
import sv.CCA.Asistencia_API.repository.HorarioClaseRepository;
import sv.CCA.Asistencia_API.repository.SesionClaseRepository;

@Service
public class SesionClaseService {

    private final SesionClaseRepository sClaseRepository;
    private final HorarioClaseRepository hClaseRepository;

    public SesionClaseService(SesionClaseRepository sClaseRepository,
                            HorarioClaseRepository hClaseRepository) {
        this.sClaseRepository = sClaseRepository;
        this.hClaseRepository = hClaseRepository;
    }

    @Transactional(readOnly = true)
    public List<SesionClase> listar() {
        return sClaseRepository.findAll();
    }

    @Transactional(readOnly = true)
    public SesionClase buscarPorId(Long id) {
        return sClaseRepository.findById(id).orElse(null);
    }

    @Transactional
    public SesionClase guardar(RegistroSesionClaseRequest solicitud) {

        HorarioClase hClase = hClaseRepository.findById(solicitud.horarioId())
                .orElseThrow(() -> new IllegalArgumentException("Horario seleccionado no existe."));

        SesionClase sClase = new SesionClase();
        sClase.setHorarioClase(hClase);
        sClase.setFecha(solicitud.fecha());
        sClase.setHoraInicio(solicitud.horaI());
        sClase.setHoraFin(solicitud.horaF());
        sClase.setEstado(solicitud.estado());

        return sClaseRepository.save(sClase);
    }
}