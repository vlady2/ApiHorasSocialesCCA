package sv.CCA.Asistencia_API.service;

import java.time.LocalDate;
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

    private final SesionClaseRepository sesionRepository;
    private final HorarioClaseRepository horarioRepository;

    public SesionClaseService(
        SesionClaseRepository sesionRepository,
        HorarioClaseRepository horarioRepository
    ) {
        this.sesionRepository = sesionRepository;
        this.horarioRepository = horarioRepository;
    }

    @Transactional(readOnly = true)
    public List<SesionClase> listar() {
        return sesionRepository.findAll();
    }

    @Transactional(readOnly = true)
    public SesionClase buscarPorId(Long id) {

        return sesionRepository.findById(id)
            .orElseThrow(() ->
                new IllegalArgumentException("La sesión no existe")
            );
    }

    @Transactional
    public SesionClase guardar(RegistroSesionClaseRequest solicitud) {

        HorarioClase horario = validarHorario(solicitud.getHorarioId());

        validarFecha(horario, solicitud.getFecha());

        if (sesionRepository.existsByHorario_IdAndFecha(
            horario.getId(),
            solicitud.getFecha()
        )) {
            throw new IllegalArgumentException(
                "Ya existe una sesión para este horario y fecha"
            );
        }

        SesionClase sesion = new SesionClase();

        sesion.setHorario(horario);
        sesion.setFecha(solicitud.getFecha());
        sesion.setHoraInicio(horario.getHoraInicio());
        sesion.setHoraFin(horario.getHoraFin());
        sesion.setEstado("PENDIENTE");

        return sesionRepository.save(sesion);
    }

    @Transactional
    public SesionClase actualizar(
        Long id,
        RegistroSesionClaseRequest solicitud
    ) {

        SesionClase sesion = buscarPorId(id);

        if (!"PENDIENTE".equals(sesion.getEstado())) {
            throw new IllegalArgumentException(
                "Solo se pueden modificar sesiones pendientes"
            );
        }

        HorarioClase horario = validarHorario(solicitud.getHorarioId());

        validarFecha(horario, solicitud.getFecha());

        if (sesionRepository.existsByHorario_IdAndFechaAndIdNot(
            horario.getId(),
            solicitud.getFecha(),
            id
        )) {
            throw new IllegalArgumentException(
                "Ya existe otra sesión para este horario y fecha"
            );
        }

        sesion.setHorario(horario);
        sesion.setFecha(solicitud.getFecha());
        sesion.setHoraInicio(horario.getHoraInicio());
        sesion.setHoraFin(horario.getHoraFin());

        return sesionRepository.save(sesion);
    }

    @Transactional
    public SesionClase actualizarEstado(Long id, String estado) {

        SesionClase sesion = buscarPorId(id);

        if (!"PENDIENTE".equals(estado)
            && !"REALIZADA".equals(estado)
            && !"CANCELADA".equals(estado)) {

            throw new IllegalArgumentException(
                "El estado indicado no es válido"
            );
        }

        if ("CANCELADA".equals(sesion.getEstado())
            && !"CANCELADA".equals(estado)) {

            throw new IllegalArgumentException(
                "Una sesión cancelada no puede cambiar de estado"
            );
        }

        sesion.setEstado(estado);

        return sesionRepository.save(sesion);
    }

    private HorarioClase validarHorario(Long horarioId) {

        HorarioClase horario = horarioRepository.findById(horarioId)
            .orElseThrow(() ->
                new IllegalArgumentException("El horario no existe")
            );

        if (!Boolean.TRUE.equals(horario.getActivo())) {
            throw new IllegalArgumentException(
                "No se puede utilizar un horario inactivo"
            );
        }

        if (!Boolean.TRUE.equals(horario.getPeriodo().getActivo())) {
            throw new IllegalArgumentException(
                "El período escolar del horario está inactivo"
            );
        }

        return horario;
    }

    private void validarFecha(HorarioClase horario, LocalDate fecha) {

        if (fecha == null) {
            throw new IllegalArgumentException(
                "La fecha de la sesión es obligatoria"
            );
        }

        LocalDate inicio = horario.getPeriodo().getFechaInicio();
        LocalDate fin = horario.getPeriodo().getFechaFin();

        if (fecha.isBefore(inicio) || fecha.isAfter(fin)) {
            throw new IllegalArgumentException(
                "La fecha debe estar dentro del período escolar"
            );
        }

        int diaSemana = fecha.getDayOfWeek().getValue();

        if (diaSemana != horario.getDiaSemana()) {
            throw new IllegalArgumentException(
                "La fecha no corresponde al día de la semana del horario"
            );
        }

        if (!horario.getHoraFin().isAfter(horario.getHoraInicio())) {
            throw new IllegalArgumentException(
                "El horario tiene horas incorrectas"
            );
        }
    }
}