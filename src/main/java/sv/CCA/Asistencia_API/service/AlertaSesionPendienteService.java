package sv.CCA.Asistencia_API.service;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import sv.CCA.Asistencia_API.entity.Notificacion;
import sv.CCA.Asistencia_API.entity.NotificacionEnvio;
import sv.CCA.Asistencia_API.entity.SesionClase;
import sv.CCA.Asistencia_API.entity.Usuario;

import sv.CCA.Asistencia_API.repository.AsistenciaRepository;
import sv.CCA.Asistencia_API.repository.NotificacionRepository;
import sv.CCA.Asistencia_API.repository.NotificacionEnvioRepository;
import sv.CCA.Asistencia_API.repository.SesionClaseRepository;
import sv.CCA.Asistencia_API.repository.UsuarioRepository;

@Service
public class AlertaSesionPendienteService {

    private static final ZoneId ZONA_HORARIA =
        ZoneId.of("America/El_Salvador");

    private final SesionClaseRepository sesionRepository;
    private final AsistenciaRepository asistenciaRepository;
    private final UsuarioRepository usuarioRepository;
    private final NotificacionRepository notificacionRepository;
    private final NotificacionEnvioRepository envioRepository;

    public AlertaSesionPendienteService(
            SesionClaseRepository sesionRepository,
            AsistenciaRepository asistenciaRepository,
            UsuarioRepository usuarioRepository,
            NotificacionRepository notificacionRepository,
            NotificacionEnvioRepository envioRepository) {

        this.sesionRepository = sesionRepository;
        this.asistenciaRepository = asistenciaRepository;
        this.usuarioRepository = usuarioRepository;
        this.notificacionRepository = notificacionRepository;
        this.envioRepository = envioRepository;
    }

    @Scheduled(
        cron = "0 */5 * * * *",
        zone = "America/El_Salvador"
    )
    @Transactional
    public void revisarSesionesPendientes() {

        LocalDateTime ahora = LocalDateTime.now(ZONA_HORARIA);

        List<SesionClase> sesiones =
            sesionRepository.findByEstadoAndFechaLessThanEqual(
                "PENDIENTE",
                ahora.toLocalDate()
            );

        List<Usuario> directores =
            usuarioRepository.findByRol_NombreAndActivoTrue("DIRECTOR");

        if (directores.isEmpty()) {
            return;
        }

        for (SesionClase sesion : sesiones) {

            if (!esDiaHabil(sesion)) {
                continue;
            }

            if (!sesionFinalizada(sesion, ahora)) {
                continue;
            }

            if (asistenciaRepository.existsBySesion_Id(sesion.getId())) {
                continue;
            }

            for (Usuario director : directores) {
                registrarAlerta(sesion, director);
            }
        }
    }

    private boolean esDiaHabil(SesionClase sesion) {

        DayOfWeek dia = sesion.getFecha().getDayOfWeek();

        return dia != DayOfWeek.SATURDAY
            && dia != DayOfWeek.SUNDAY;
    }

    private boolean sesionFinalizada(
            SesionClase sesion,
            LocalDateTime ahora) {

        if (sesion.getFecha().isBefore(ahora.toLocalDate())) {
            return true;
        }

        LocalTime horaActual = ahora.toLocalTime();

        return sesion.getFecha().equals(ahora.toLocalDate())
            && !sesion.getHoraFin().isAfter(horaActual);
    }

    private void registrarAlerta(
            SesionClase sesion,
            Usuario director) {

        boolean existe = notificacionRepository
            .existsBySesion_IdAndEventoAndUsuarioDestino_Id(
                sesion.getId(),
                "SESION_PENDIENTE",
                director.getId()
            );

        if (existe) {
            return;
        }

        Notificacion notificacion = new Notificacion();

        notificacion.setSesion(sesion);
        notificacion.setUsuarioDestino(director);
        notificacion.setEvento("SESION_PENDIENTE");

        notificacion.setMensaje(
            "La sesión de clase con ID " + sesion.getId()
            + ", correspondiente al día " + sesion.getFecha()
            + ", programada de " + sesion.getHoraInicio()
            + " a " + sesion.getHoraFin()
            + ", terminó sin registros de asistencia."
        );

        notificacion = notificacionRepository.save(notificacion);

        if (StringUtils.hasText(director.getCorreo())) {
            crearEnvio(
                notificacion,
                "CORREO",
                director.getCorreo()
            );
        }

        if (StringUtils.hasText(director.getTelefono())) {
            crearEnvio(
                notificacion,
                "SMS",
                director.getTelefono()
            );
        }
    }

    private void crearEnvio(
            Notificacion notificacion,
            String canal,
            String destino) {

        NotificacionEnvio envio = new NotificacionEnvio();

        envio.setNotificacion(notificacion);
        envio.setCanal(canal);
        envio.setDestino(destino);
        envio.setEstado("PENDIENTE");
        envio.setIntentos(0);

        envioRepository.save(envio);
    }
}