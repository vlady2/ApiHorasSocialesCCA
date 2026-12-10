package sv.CCA.Asistencia_API.service;

import java.time.LocalTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sv.CCA.Asistencia_API.dto.RegistroHorarioClaseRequest;
import sv.CCA.Asistencia_API.entity.*;
import sv.CCA.Asistencia_API.repository.*;

@Service
public class HorarioClaseService {

    private final HorarioClaseRepository horarioRepository;
    private final SeccionRepository seccionRepository;
    private final PeriodoEscolarRepository periodoRepository;
    private final OfertaAsgRepository ofertaRepository;

    public HorarioClaseService(
            HorarioClaseRepository horarioRepository,
            SeccionRepository seccionRepository,
            PeriodoEscolarRepository periodoRepository,
            OfertaAsgRepository ofertaRepository) {

        this.horarioRepository = horarioRepository;
        this.seccionRepository = seccionRepository;
        this.periodoRepository = periodoRepository;
        this.ofertaRepository = ofertaRepository;
    }

    // LISTAR HORARIOS
    public List<HorarioClase> listar() {
        return horarioRepository.findAll();
    }

    // BUSCAR HORARIO POR ID
    public HorarioClase buscarPorId(Long id) {
        return horarioRepository.findById(id).orElse(null);
    }

    // REGISTRAR HORARIO
    @Transactional
    public HorarioClase guardar(RegistroHorarioClaseRequest solicitud) {

        Seccion seccion = buscarSeccion(solicitud.seccionId());
        PeriodoEscolar periodo = buscarPeriodo(solicitud.periodoId());

        validarSeccionActiva(seccion);
        validarPeriodoActivo(periodo);

        OfertaAsg oferta = validarOferta(
            solicitud.ofertaId(),
            solicitud.tipoSesion(),
            seccion,
            periodo
        );

        validarHoras(solicitud.horaInicio(), solicitud.horaFin());

        validarCruceHorario(
            solicitud.seccionId(),
            solicitud.periodoId(),
            solicitud.diaSemana(),
            solicitud.horaInicio(),
            solicitud.horaFin(),
            null
        );

        HorarioClase horario = new HorarioClase();

        horario.setSeccion(seccion);
        horario.setPeriodo(periodo);
        horario.setOferta(oferta);
        horario.setTipoSesion(solicitud.tipoSesion());
        horario.setDiaSemana(solicitud.diaSemana());
        horario.setHoraInicio(solicitud.horaInicio());
        horario.setHoraFin(solicitud.horaFin());
        horario.setActivo(true);

        return horarioRepository.save(horario);
    }

    // ACTUALIZAR HORARIO
    @Transactional
    public HorarioClase actualizar(
            Long id,
            RegistroHorarioClaseRequest solicitud) {

        HorarioClase horario = horarioRepository.findById(id).orElse(null);

        if (horario == null) {
            return null;
        }

        Seccion seccion = buscarSeccion(solicitud.seccionId());
        PeriodoEscolar periodo = buscarPeriodo(solicitud.periodoId());

        validarSeccionActiva(seccion);
        validarPeriodoActivo(periodo);

        OfertaAsg oferta = validarOferta(
            solicitud.ofertaId(),
            solicitud.tipoSesion(),
            seccion,
            periodo
        );

        validarHoras(solicitud.horaInicio(), solicitud.horaFin());

        validarCruceHorario(
            solicitud.seccionId(),
            solicitud.periodoId(),
            solicitud.diaSemana(),
            solicitud.horaInicio(),
            solicitud.horaFin(),
            id
        );

        horario.setSeccion(seccion);
        horario.setPeriodo(periodo);
        horario.setOferta(oferta);
        horario.setTipoSesion(solicitud.tipoSesion());
        horario.setDiaSemana(solicitud.diaSemana());
        horario.setHoraInicio(solicitud.horaInicio());
        horario.setHoraFin(solicitud.horaFin());

        return horarioRepository.save(horario);
    }

    // DESACTIVAR HORARIO
    @Transactional
    public HorarioClase desactivar(Long id) {

        HorarioClase horario = horarioRepository.findById(id).orElse(null);

        if (horario == null) {
            return null;
        }

        horario.setActivo(false);

        return horarioRepository.save(horario);
    }

    // ACTIVAR HORARIO
    @Transactional
    public HorarioClase activar(Long id) {

        HorarioClase horario = horarioRepository.findById(id).orElse(null);

        if (horario == null) {
            return null;
        }

        validarSeccionActiva(horario.getSeccion());
        validarPeriodoActivo(horario.getPeriodo());

        Long ofertaId = null;

        if (horario.getOferta() != null) {
            ofertaId = horario.getOferta().getId();
        }

        // Volver a validar el tipo de horario según el nivel,
        // la oferta, la sección y el período.
        OfertaAsg oferta = validarOferta(
            ofertaId,
            horario.getTipoSesion(),
            horario.getSeccion(),
            horario.getPeriodo()
        );

        horario.setOferta(oferta);

        validarCruceHorario(
            horario.getSeccion().getId(),
            horario.getPeriodo().getId(),
            horario.getDiaSemana(),
            horario.getHoraInicio(),
            horario.getHoraFin(),
            id
        );

        horario.setActivo(true);

        return horarioRepository.save(horario);
    }

    // BUSCAR SECCION
    private Seccion buscarSeccion(Long id) {

        return seccionRepository.findById(id)
            .orElseThrow(() ->
                new IllegalArgumentException(
                    "La sección seleccionada no existe."
                )
            );
    }

    // BUSCAR PERIODO
    private PeriodoEscolar buscarPeriodo(Long id) {

        return periodoRepository.findById(id)
            .orElseThrow(() ->
                new IllegalArgumentException(
                    "El período escolar seleccionado no existe."
                )
            );
    }

    // VALIDAR SECCION ACTIVA
    private void validarSeccionActiva(Seccion seccion) {

        if (!Boolean.TRUE.equals(seccion.getActivo())) {
            throw new IllegalArgumentException(
                "No se puede utilizar una sección inactiva."
            );
        }
    }

    // VALIDAR PERIODO ACTIVO
    private void validarPeriodoActivo(PeriodoEscolar periodo) {

        if (!Boolean.TRUE.equals(periodo.getActivo())) {
            throw new IllegalArgumentException(
                "No se puede utilizar un período escolar inactivo."
            );
        }
    }

    // VALIDAR TIPO DE HORARIO SEGUN NIVEL EDUCATIVO
    private void validarTipoSegunNivel(
            String tipoSesion,
            Seccion seccion) {

        if (seccion.getNivelEducativo() == null ||
                seccion.getNivelEducativo().getNombre() == null) {

            throw new IllegalArgumentException(
                "La sección no tiene un nivel educativo válido."
            );
        }

        String nivel = seccion.getNivelEducativo()
            .getNombre().trim();

        if ("Bachillerato".equalsIgnoreCase(nivel)) {

            if (!"ASIGNATURA".equals(tipoSesion)) {
                throw new IllegalArgumentException(
                    "Las secciones de Bachillerato solamente pueden "
                    + "tener horarios de tipo ASIGNATURA."
                );
            }

        } else if ("Parvularia".equalsIgnoreCase(nivel) ||
                   "Tercer Ciclo".equalsIgnoreCase(nivel)) {

            if (!"SECCION".equals(tipoSesion)) {
                throw new IllegalArgumentException(
                    "Las secciones de Parvularia y Básica hasta noveno "
                    + "solamente pueden tener horarios de tipo SECCION."
                );
            }

        } else {

            throw new IllegalArgumentException(
                "El nivel educativo de la sección no está configurado "
                + "para utilizar horarios."
            );
        }
    }

    // VALIDAR OFERTA DE ASIGNATURA
    private OfertaAsg validarOferta(
            Long ofertaId,
            String tipoSesion,
            Seccion seccion,
            PeriodoEscolar periodo) {

        // Primero validar el tipo de horario según el nivel.
        validarTipoSegunNivel(tipoSesion, seccion);

        if ("SECCION".equals(tipoSesion)) {

            if (ofertaId != null) {
                throw new IllegalArgumentException(
                    "Los horarios de tipo SECCION no deben tener "
                    + "una oferta de asignatura."
                );
            }

            return null;
        }

        if ("ASIGNATURA".equals(tipoSesion)) {

            if (ofertaId == null) {
                throw new IllegalArgumentException(
                    "Debe seleccionar una oferta para los horarios "
                    + "de tipo ASIGNATURA."
                );
            }

            OfertaAsg oferta = ofertaRepository.findById(ofertaId)
                .orElseThrow(() ->
                    new IllegalArgumentException(
                        "La oferta de asignatura no existe."
                    )
                );

            if (!Boolean.TRUE.equals(oferta.getActiva())) {
                throw new IllegalArgumentException(
                    "La oferta de asignatura seleccionada está inactiva."
                );
            }

            if (!oferta.getSeccion().getId().equals(seccion.getId())) {
                throw new IllegalArgumentException(
                    "La oferta de asignatura no pertenece "
                    + "a la sección seleccionada."
                );
            }

            if (!oferta.getPeriodo().getId().equals(periodo.getId())) {
                throw new IllegalArgumentException(
                    "La oferta de asignatura no pertenece "
                    + "al período escolar seleccionado."
                );
            }

            return oferta;
        }

        throw new IllegalArgumentException(
            "El tipo de sesión no es válido."
        );
    }

    // VALIDAR HORAS
    private void validarHoras(
            LocalTime horaInicio,
            LocalTime horaFin) {

        if (horaInicio == null || horaFin == null) {
            throw new IllegalArgumentException(
                "Debe indicar la hora de inicio y finalización."
            );
        }

        if (!horaFin.isAfter(horaInicio)) {
            throw new IllegalArgumentException(
                "La hora de finalización debe ser posterior "
                + "a la hora de inicio."
            );
        }
    }

    // VALIDAR CRUCES DE HORARIOS
    private void validarCruceHorario(
            Long seccionId,
            Long periodoId,
            Integer diaSemana,
            LocalTime horaInicio,
            LocalTime horaFin,
            Long idExcluir) {

        boolean existeCruce;

        if (idExcluir == null) {

            existeCruce = horarioRepository.existeCruceHorario(
                seccionId,
                periodoId,
                diaSemana,
                horaInicio,
                horaFin
            );

        } else {

            existeCruce = horarioRepository.existeCruceHorarioExcluyendo(
                seccionId,
                periodoId,
                diaSemana,
                horaInicio,
                horaFin,
                idExcluir
            );
        }

        if (existeCruce) {
            throw new IllegalArgumentException(
                "El horario se cruza con otro horario activo "
                + "de esta sección y período escolar."
            );
        }
    }
}