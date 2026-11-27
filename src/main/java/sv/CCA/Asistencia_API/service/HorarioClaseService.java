package sv.CCA.Asistencia_API.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sv.CCA.Asistencia_API.dto.RegistroHorarioClaseRequest;
import sv.CCA.Asistencia_API.entity.HorarioClase;
import sv.CCA.Asistencia_API.entity.OfertaAsg;
import sv.CCA.Asistencia_API.entity.PeriodoEscolar;
import sv.CCA.Asistencia_API.entity.Seccion;
import sv.CCA.Asistencia_API.repository.HorarioClaseRepository;
import sv.CCA.Asistencia_API.repository.OfertaAsgRepository;
import sv.CCA.Asistencia_API.repository.PeriodoEscolarRepository;
import sv.CCA.Asistencia_API.repository.SeccionRepository;

@Service
public class HorarioClaseService {

    private final HorarioClaseRepository horarioClaseRepository;
    private final SeccionRepository seccionRepository;
    private final PeriodoEscolarRepository periodoEscolarRepository;
    private final OfertaAsgRepository ofertaAsgRepository;

    public HorarioClaseService(HorarioClaseRepository horarioClaseRepository,
                                SeccionRepository seccionRepository,
                                PeriodoEscolarRepository periodoEscolarRepository,
                                OfertaAsgRepository ofertaAsgRepository) {
        this.horarioClaseRepository = horarioClaseRepository;
        this.seccionRepository = seccionRepository;
        this.periodoEscolarRepository = periodoEscolarRepository;
        this.ofertaAsgRepository = ofertaAsgRepository;
    }

    @Transactional(readOnly = true)
    public List<HorarioClase> listar() {
        return horarioClaseRepository.findAll();
    }

    @Transactional(readOnly = true)
    public HorarioClase buscarPorId(Long id) {
        return horarioClaseRepository.findById(id).orElse(null);
    }

    @Transactional
    public HorarioClase guardar(RegistroHorarioClaseRequest solicitud) {
        
        Seccion seccion = seccionRepository.findById(solicitud.seccionId())
                .orElseThrow(() -> new IllegalArgumentException("La seccion seleccionado no existe."));
        
        PeriodoEscolar periodoEscolar = periodoEscolarRepository.findById(solicitud.periodoId())
                .orElseThrow(() -> new IllegalArgumentException("El periodo seleccionado no existe."));

        OfertaAsg ofertaAsg = ofertaAsgRepository.findById(solicitud.ofertaId())
                .orElseThrow(() -> new IllegalArgumentException("Oferta seleccionado no existe."));

        HorarioClase aSec = new HorarioClase();
        aSec.setSeccion(seccion);;
        aSec.setPeriodoEscolar(periodoEscolar);;
        aSec.setOfertaAsg(ofertaAsg);
        aSec.setTipoSesion(solicitud.tipoSesion());
        aSec.setDiaSemana(solicitud.diaSemana());
        aSec.setHoraInicio(solicitud.horaI());
        aSec.setHoraFin(solicitud.horaF());;
        aSec.setActivo(true);

        return horarioClaseRepository.save(aSec);
    }
}