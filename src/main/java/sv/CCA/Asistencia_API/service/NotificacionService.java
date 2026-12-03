package sv.CCA.Asistencia_API.service;

import java.util.ArrayList;
import java.util.List;

import sv.CCA.Asistencia_API.entity.Incidencia;
import sv.CCA.Asistencia_API.entity.Estudiante;
import sv.CCA.Asistencia_API.entity.Asistencia;
import sv.CCA.Asistencia_API.entity.Responsable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sv.CCA.Asistencia_API.dto.RegistroNotificacionRequest;
import sv.CCA.Asistencia_API.dto.NotificacionResponse;
import sv.CCA.Asistencia_API.dto.NotificacionEnvioResponse;

import sv.CCA.Asistencia_API.entity.Notificacion;
import sv.CCA.Asistencia_API.entity.NotificacionEnvio;
import sv.CCA.Asistencia_API.entity.SesionClase;
import sv.CCA.Asistencia_API.entity.Justificacion;

import sv.CCA.Asistencia_API.repository.NotificacionRepository;
import sv.CCA.Asistencia_API.repository.NotificacionEnvioRepository;
import sv.CCA.Asistencia_API.repository.EstudianteRepository;
import sv.CCA.Asistencia_API.repository.ResponsableRepository;
import sv.CCA.Asistencia_API.repository.AsistenciaRepository;
import sv.CCA.Asistencia_API.repository.IncidenciaRepository;
import sv.CCA.Asistencia_API.repository.SesionClaseRepository;

@Service
public class NotificacionService {

    private final NotificacionRepository notificacionRepository;
    private final NotificacionEnvioRepository envioRepository;
    private final EstudianteRepository estudianteRepository;
    private final ResponsableRepository responsableRepository;
    private final AsistenciaRepository asistenciaRepository;
    private final IncidenciaRepository incidenciaRepository;
    private final SesionClaseRepository sesionRepository;

    public NotificacionService(
            NotificacionRepository notificacionRepository,
            NotificacionEnvioRepository envioRepository,
            EstudianteRepository estudianteRepository,
            ResponsableRepository responsableRepository,
            AsistenciaRepository asistenciaRepository,
            IncidenciaRepository incidenciaRepository,
            SesionClaseRepository sesionRepository) {

        this.notificacionRepository = notificacionRepository;
        this.envioRepository = envioRepository;
        this.estudianteRepository = estudianteRepository;
        this.responsableRepository = responsableRepository;
        this.asistenciaRepository = asistenciaRepository;
        this.incidenciaRepository = incidenciaRepository;
        this.sesionRepository = sesionRepository;
    }

    @Transactional
    public NotificacionResponse registrar(RegistroNotificacionRequest request) {

        validarEvento(request.getEvento());

        String canal = request.getCanal().trim().toUpperCase();

        if (!canal.equals("CORREO") && !canal.equals("SMS")) {
            throw new IllegalArgumentException("El canal debe ser CORREO o SMS");
        }

        Notificacion notificacion = new Notificacion();

        notificacion.setEvento(request.getEvento().trim().toUpperCase());
        notificacion.setMensaje(request.getMensaje().trim());

        if (request.getEstudianteId() != null) {
            Estudiante estudiante = estudianteRepository.findById(request.getEstudianteId())
                    .orElseThrow(() -> new IllegalArgumentException("Estudiante no encontrado"));

            notificacion.setEstudiante(estudiante);
        }

        if (request.getResponsableId() != null) {
            Responsable responsable = responsableRepository.findById(request.getResponsableId())
                    .orElseThrow(() -> new IllegalArgumentException("Responsable no encontrado"));

            notificacion.setResponsable(responsable);
        }

        if (request.getAsistenciaId() != null) {
            Asistencia asistencia = asistenciaRepository.findById(request.getAsistenciaId())
                    .orElseThrow(() -> new IllegalArgumentException("Asistencia no encontrada"));

            notificacion.setAsistencia(asistencia);
        }

        if (request.getIncidenciaId() != null) {
            Incidencia incidencia = incidenciaRepository.findById(request.getIncidenciaId())
                    .orElseThrow(() -> new IllegalArgumentException("Incidencia no encontrada"));

            notificacion.setIncidencia(incidencia);
        }

        if (request.getSesionId() != null) {
            SesionClase sesion = sesionRepository.findById(request.getSesionId())
                    .orElseThrow(() -> new IllegalArgumentException("Sesión no encontrada"));

            notificacion.setSesion(sesion);
        }

        Notificacion guardada = notificacionRepository.save(notificacion);

        NotificacionEnvio envio = new NotificacionEnvio();
        envio.setNotificacion(guardada);
        envio.setCanal(canal);
        envio.setDestino(request.getDestino().trim());
        envio.setEstado("PENDIENTE");
        envio.setIntentos(0);

        envioRepository.save(envio);

        return convertirResponse(guardada);
    }

    @Transactional(readOnly = true)
    public List<NotificacionResponse> listarTodas() {

        return notificacionRepository.findAllByOrderByCreadaEnDesc()
                .stream()
                .map(this::convertirResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public NotificacionResponse buscarPorId(Long id) {

        Notificacion notificacion = notificacionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Notificación no encontrada"));

        return convertirResponse(notificacion);
    }

    @Transactional(readOnly = true)
    public List<NotificacionResponse> listarPorEstudiante(Long estudianteId) {

        return notificacionRepository.findByEstudiante_IdOrderByCreadaEnDesc(estudianteId)
                .stream()
                .map(this::convertirResponse)
                .toList();
    }

    private void validarEvento(String evento) {

        if (evento == null) {
            throw new IllegalArgumentException("El evento es obligatorio");
        }

        List<String> eventosPermitidos = List.of(
                "AUSENCIA",
                "INCIDENCIA",
                "INCIDENCIA_MUY_GRAVE",
                "SESION_PENDIENTE",
                "JUSTIFICACION_REGISTRADA",
                "JUSTIFICACION_APROBADA",
                "JUSTIFICACION_RECHAZADA"
        );

        if (!eventosPermitidos.contains(evento.trim().toUpperCase())) {
            throw new IllegalArgumentException("Evento de notificación no válido");
        }
    }

    private NotificacionResponse convertirResponse(Notificacion notificacion) {

        NotificacionResponse response = new NotificacionResponse();

        response.setId(notificacion.getId());
        response.setEvento(notificacion.getEvento());
        response.setMensaje(notificacion.getMensaje());
        response.setCreadaEn(notificacion.getCreadaEn());

        response.setEstudianteId(
                notificacion.getEstudiante() != null
                        ? notificacion.getEstudiante().getId() : null);

        response.setResponsableId(
                notificacion.getResponsable() != null
                        ? notificacion.getResponsable().getId() : null);

        response.setAsistenciaId(
                notificacion.getAsistencia() != null
                        ? notificacion.getAsistencia().getId() : null);

        response.setIncidenciaId(
                notificacion.getIncidencia() != null
                        ? notificacion.getIncidencia().getId() : null);

        response.setSesionId(
                notificacion.getSesion() != null
                        ? notificacion.getSesion().getId() : null);

        List<NotificacionEnvioResponse> envios = envioRepository
                .findByNotificacion_IdOrderByCreadoEnAsc(notificacion.getId())
                .stream()
                .map(this::convertirEnvioResponse)
                .toList();

        response.setEnvios(envios);

        return response;
    }

    private NotificacionEnvioResponse convertirEnvioResponse(NotificacionEnvio envio) {

        NotificacionEnvioResponse response = new NotificacionEnvioResponse();

        response.setId(envio.getId());
        response.setCanal(envio.getCanal());
        response.setDestino(envio.getDestino());
        response.setEstado(envio.getEstado());
        response.setIntentos(envio.getIntentos());
        response.setUltimoError(envio.getUltimoError());
        response.setEnviadaEn(envio.getEnviadaEn());
        response.setUltimoIntentoEn(envio.getUltimoIntentoEn());

        return response;
    }
    
    @Transactional
    public void registrarAusencia(Asistencia asistencia) {

        Estudiante estudiante = asistencia.getEstudiante();
        Responsable responsable = estudiante.getResponsable();

        Notificacion notificacion = new Notificacion();

        notificacion.setEvento("AUSENCIA");
        notificacion.setEstudiante(estudiante);
        notificacion.setAsistencia(asistencia);
        notificacion.setSesion(asistencia.getSesion());

        if (responsable != null) {
                notificacion.setResponsable(responsable);
        }

        String mensaje = "Se informa que el estudiante "
                + estudiante.getNombres() + " "
                + estudiante.getApellidos()
                + " no asistió a clases.";

        notificacion.setMensaje(mensaje);

        Notificacion guardada = notificacionRepository.save(notificacion);

        // Preparar envío por correo
        if (responsable != null
                && responsable.getCorreo() != null
                && !responsable.getCorreo().isBlank()) {

                NotificacionEnvio envioCorreo = new NotificacionEnvio();

                envioCorreo.setNotificacion(guardada);
                envioCorreo.setCanal("CORREO");
                envioCorreo.setDestino(responsable.getCorreo());
                envioCorreo.setEstado("PENDIENTE");
                envioCorreo.setIntentos(0);

                envioRepository.save(envioCorreo);
        }

        // Preparar envío por SMS
        if (responsable != null
                && responsable.getTelefono() != null
                && !responsable.getTelefono().isBlank()) {

                NotificacionEnvio envioSMS = new NotificacionEnvio();

                envioSMS.setNotificacion(guardada);
                envioSMS.setCanal("SMS");
                envioSMS.setDestino(responsable.getTelefono());
                envioSMS.setEstado("PENDIENTE");
                envioSMS.setIntentos(0);

                envioRepository.save(envioSMS);
        }
    }

    @Transactional
        public void registrarIncidencia(Incidencia incidencia) {

        Estudiante estudiante = incidencia.getEstudiante();
        Responsable responsable = estudiante.getResponsable();

        String gravedad = String.valueOf(
                incidencia.getTipoIncidencia().getNivelGravedad()
        );

        String evento = "MUY_GRAVE".equals(gravedad)
                ? "INCIDENCIA_MUY_GRAVE"
                : "INCIDENCIA";

        Notificacion notificacion = new Notificacion();

        notificacion.setEvento(evento);
        notificacion.setEstudiante(estudiante);
        notificacion.setIncidencia(incidencia);

        if (responsable != null) {
                notificacion.setResponsable(responsable);
        }

        String mensaje = "Se informa que el estudiante "
                + estudiante.getNombres() + " "
                + estudiante.getApellidos()
                + " tiene registrada una incidencia de gravedad "
                + gravedad + ". Detalle: "
                + incidencia.getDescripcion();

        notificacion.setMensaje(mensaje);

        Notificacion guardada = notificacionRepository.save(notificacion);

        // Preparar envío por correo
        if (responsable != null
                && responsable.getCorreo() != null
                && !responsable.getCorreo().isBlank()) {

                NotificacionEnvio envioCorreo = new NotificacionEnvio();

                envioCorreo.setNotificacion(guardada);
                envioCorreo.setCanal("CORREO");
                envioCorreo.setDestino(responsable.getCorreo());
                envioCorreo.setEstado("PENDIENTE");
                envioCorreo.setIntentos(0);

                envioRepository.save(envioCorreo);
        }

        // Preparar envío por SMS
        if (responsable != null
                && responsable.getTelefono() != null
                && !responsable.getTelefono().isBlank()) {

                NotificacionEnvio envioSMS = new NotificacionEnvio();

                envioSMS.setNotificacion(guardada);
                envioSMS.setCanal("SMS");
                envioSMS.setDestino(responsable.getTelefono());
                envioSMS.setEstado("PENDIENTE");
                envioSMS.setIntentos(0);

                envioRepository.save(envioSMS);
        }
    }
    @Transactional
        public void registrarJustificacion(
        Justificacion justificacion,
        String evento
        ) {

        Estudiante estudiante = justificacion.getEstudiante();
        Responsable responsable = estudiante.getResponsable();

        Notificacion notificacion = new Notificacion();

        notificacion.setEvento(evento);
        notificacion.setEstudiante(estudiante);
        notificacion.setResponsable(responsable);
        notificacion.setAsistencia(justificacion.getAsistencia());
        notificacion.setSesion(justificacion.getAsistencia().getSesion());

        String mensaje;

        switch (evento) {

                case "JUSTIFICACION_REGISTRADA":
                mensaje = "Se ha registrado una justificación de inasistencia "
                        + "para el estudiante "
                        + estudiante.getNombres() + " "
                        + estudiante.getApellidos()
                        + ". La solicitud se encuentra pendiente de revisión.";
                break;

                case "JUSTIFICACION_APROBADA":
                mensaje = "La justificación de inasistencia del estudiante "
                        + estudiante.getNombres() + " "
                        + estudiante.getApellidos()
                        + " ha sido APROBADA.";
                break;

                case "JUSTIFICACION_RECHAZADA":
                mensaje = "La justificación de inasistencia del estudiante "
                        + estudiante.getNombres() + " "
                        + estudiante.getApellidos()
                        + " ha sido RECHAZADA.";
                break;

                default:
                throw new IllegalArgumentException(
                        "El evento de justificación no es válido"
                );
        }

        notificacion.setMensaje(mensaje);

        Notificacion guardada = notificacionRepository.save(notificacion);

        // Preparar envío por correo
        if (responsable != null
                && responsable.getCorreo() != null
                && !responsable.getCorreo().isBlank()) {

                NotificacionEnvio envioCorreo = new NotificacionEnvio();

                envioCorreo.setNotificacion(guardada);
                envioCorreo.setCanal("CORREO");
                envioCorreo.setDestino(responsable.getCorreo());
                envioCorreo.setEstado("PENDIENTE");
                envioCorreo.setIntentos(0);

                envioRepository.save(envioCorreo);
        }

        // Preparar envío por SMS
        if (responsable != null
                && responsable.getTelefono() != null
                && !responsable.getTelefono().isBlank()) {

                NotificacionEnvio envioSMS = new NotificacionEnvio();

                envioSMS.setNotificacion(guardada);
                envioSMS.setCanal("SMS");
                envioSMS.setDestino(responsable.getTelefono());
                envioSMS.setEstado("PENDIENTE");
                envioSMS.setIntentos(0);

                envioRepository.save(envioSMS);
        }
        }
}