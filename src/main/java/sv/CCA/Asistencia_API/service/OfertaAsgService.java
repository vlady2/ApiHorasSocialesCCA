package sv.CCA.Asistencia_API.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sv.CCA.Asistencia_API.dto.RegistroOfertaAsgRequest;
import sv.CCA.Asistencia_API.entity.Asignatura;
import sv.CCA.Asistencia_API.entity.OfertaAsg;
import sv.CCA.Asistencia_API.entity.PeriodoEscolar;
import sv.CCA.Asistencia_API.entity.Seccion;
import sv.CCA.Asistencia_API.repository.AsignaturaRepository;
import sv.CCA.Asistencia_API.repository.OfertaAsgRepository;
import sv.CCA.Asistencia_API.repository.PeriodoEscolarRepository;
import sv.CCA.Asistencia_API.repository.SeccionRepository;

@Service
public class OfertaAsgService {

    private final OfertaAsgRepository ofertaAsgRepository;
    private final AsignaturaRepository asignaturaRepository;
    private final SeccionRepository seccionRepository;
    private final PeriodoEscolarRepository pEscolarRepository;

    public OfertaAsgService(OfertaAsgRepository ofertaAsgRepository,
                            AsignaturaRepository asignaturaRepository,
                            SeccionRepository seccionRepository,
                            PeriodoEscolarRepository pEscolarRepository) {
        this.ofertaAsgRepository = ofertaAsgRepository;
        this.asignaturaRepository = asignaturaRepository;
        this.seccionRepository = seccionRepository;
        this.pEscolarRepository = pEscolarRepository;
    }

    @Transactional(readOnly = true)
    public List<OfertaAsg> listar() {
        return ofertaAsgRepository.findAll();
    }

    @Transactional(readOnly = true)
    public OfertaAsg buscarPorId(Long id) {
        return ofertaAsgRepository.findById(id).orElse(null);
    }

    @Transactional
    public OfertaAsg guardar(RegistroOfertaAsgRequest solicitud) {
        
        Asignatura asignatura = asignaturaRepository.findById(solicitud.asignaturaId())
                .orElseThrow(() -> new IllegalArgumentException("La asignatura seleccionado no existe."));

        Seccion seccion = seccionRepository.findById(solicitud.seccionId())
                .orElseThrow(() -> new IllegalArgumentException("La seccion seleccionado no existe."));

        PeriodoEscolar pEscolar = pEscolarRepository.findById(solicitud.periodoId())
                .orElseThrow(() -> new IllegalArgumentException("El periodo seleccionado no existe."));

        OfertaAsg ofertaAsg = new OfertaAsg();
        ofertaAsg.setAsignatura(asignatura);;
        ofertaAsg.setASeccion(seccion);;
        ofertaAsg.setPEscolar(pEscolar);;
        ofertaAsg.setActiva(true);

        return ofertaAsgRepository.save(ofertaAsg);
    }
}