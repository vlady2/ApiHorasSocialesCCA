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
    private final PeriodoEscolarRepository periodoEscolarRepository;

    public OfertaAsgService(
            OfertaAsgRepository ofertaAsgRepository,
            AsignaturaRepository asignaturaRepository,
            SeccionRepository seccionRepository,
            PeriodoEscolarRepository periodoEscolarRepository) {

        this.ofertaAsgRepository = ofertaAsgRepository;
        this.asignaturaRepository = asignaturaRepository;
        this.seccionRepository = seccionRepository;
        this.periodoEscolarRepository = periodoEscolarRepository;
    }

    // LISTAR TODAS LAS OFERTAS
    @Transactional(readOnly = true)
    public List<OfertaAsg> listar() {
        return ofertaAsgRepository.findAll();
    }

    // BUSCAR OFERTA POR ID
    @Transactional(readOnly = true)
    public OfertaAsg buscarPorId(Long id) {
        return ofertaAsgRepository.findById(id).orElse(null);
    }

    // REGISTRAR OFERTA
    @Transactional
    public OfertaAsg guardar(RegistroOfertaAsgRequest solicitud) {

        Asignatura asignatura = buscarAsignatura(solicitud.asignaturaId());
        Seccion seccion = buscarSeccion(solicitud.seccionId());
        PeriodoEscolar periodo = buscarPeriodo(solicitud.periodoId());

        validarEntidadesActivas(asignatura, seccion, periodo);

        validarOfertaDuplicada(
            solicitud.asignaturaId(),
            solicitud.seccionId(),
            solicitud.periodoId()
        );

        OfertaAsg oferta = new OfertaAsg();

        oferta.setAsignatura(asignatura);
        oferta.setSeccion(seccion);
        oferta.setPeriodo(periodo);
        oferta.setActiva(true);

        return ofertaAsgRepository.save(oferta);
    }

    // ACTUALIZAR OFERTA
    @Transactional
    public OfertaAsg actualizar(
            Long id,
            RegistroOfertaAsgRequest solicitud) {

        OfertaAsg oferta = buscarPorId(id);

        if (oferta == null) {
            return null;
        }

        Asignatura asignatura = buscarAsignatura(solicitud.asignaturaId());
        Seccion seccion = buscarSeccion(solicitud.seccionId());
        PeriodoEscolar periodo = buscarPeriodo(solicitud.periodoId());

        validarEntidadesActivas(asignatura, seccion, periodo);

        boolean duplicada =
            ofertaAsgRepository
                .existsByAsignatura_IdAndSeccion_IdAndPeriodo_IdAndIdNot(
                    solicitud.asignaturaId(),
                    solicitud.seccionId(),
                    solicitud.periodoId(),
                    id
                );

        if (duplicada) {
            throw new IllegalArgumentException(
                "Ya existe una oferta con esa asignatura, sección y período escolar."
            );
        }

        oferta.setAsignatura(asignatura);
        oferta.setSeccion(seccion);
        oferta.setPeriodo(periodo);

        return ofertaAsgRepository.save(oferta);
    }

    // DESACTIVAR OFERTA
    @Transactional
    public OfertaAsg desactivar(Long id) {

        OfertaAsg oferta = buscarPorId(id);

        if (oferta == null) {
            return null;
        }

        oferta.setActiva(false);

        return ofertaAsgRepository.save(oferta);
    }

    // ACTIVAR OFERTA
    @Transactional
    public OfertaAsg activar(Long id) {

        OfertaAsg oferta = buscarPorId(id);

        if (oferta == null) {
            return null;
        }

        validarEntidadesActivas(
            oferta.getAsignatura(),
            oferta.getSeccion(),
            oferta.getPeriodo()
        );

        oferta.setActiva(true);

        return ofertaAsgRepository.save(oferta);
    }

    // BUSCAR ASIGNATURA
    private Asignatura buscarAsignatura(Long id) {

        return asignaturaRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException(
                "La asignatura seleccionada no existe."
            ));
    }

    // BUSCAR SECCION
    private Seccion buscarSeccion(Long id) {

        return seccionRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException(
                "La sección seleccionada no existe."
            ));
    }

    // BUSCAR PERIODO ESCOLAR
    private PeriodoEscolar buscarPeriodo(Long id) {

        return periodoEscolarRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException(
                "El período escolar seleccionado no existe."
            ));
    }

    // VALIDAR ENTIDADES Y REGLAS DE NEGOCIO
    private void validarEntidadesActivas(
            Asignatura asignatura,
            Seccion seccion,
            PeriodoEscolar periodo) {

        if (!Boolean.TRUE.equals(asignatura.getActiva())) {
            throw new IllegalArgumentException(
                "No se puede utilizar una asignatura inactiva."
            );
        }

        if (!Boolean.TRUE.equals(seccion.getActivo())) {
            throw new IllegalArgumentException(
                "No se puede utilizar una sección inactiva."
            );
        }

        if (!Boolean.TRUE.equals(periodo.getActivo())) {
            throw new IllegalArgumentException(
                "No se puede utilizar un período escolar inactivo."
            );
        }

        // VALIDAR QUE LA SECCION SEA DE BACHILLERATO
        if (seccion.getNivelEducativo() == null ||
                seccion.getNivelEducativo().getNombre() == null ||
                !"Bachillerato".equalsIgnoreCase(
                    seccion.getNivelEducativo().getNombre().trim()
                )) {

            throw new IllegalArgumentException(
                "No se pueden asignar materias a esta sección. "
                + "Las asignaturas solamente están permitidas "
                + "para secciones de Bachillerato."
            );
        }
    }

    // VALIDAR OFERTA DUPLICADA
    private void validarOfertaDuplicada(
            Long asignaturaId,
            Long seccionId,
            Long periodoId) {

        boolean existe =
            ofertaAsgRepository
                .existsByAsignatura_IdAndSeccion_IdAndPeriodo_Id(
                    asignaturaId,
                    seccionId,
                    periodoId
                );

        if (existe) {
            throw new IllegalArgumentException(
                "Ya existe una oferta con esa asignatura, sección y período escolar."
            );
        }
    }
}