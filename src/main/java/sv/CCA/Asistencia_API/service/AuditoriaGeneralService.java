package sv.CCA.Asistencia_API.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import sv.CCA.Asistencia_API.dto.AuditoriaGeneralResponse;
import sv.CCA.Asistencia_API.entity.AuditoriaGeneral;
import sv.CCA.Asistencia_API.entity.Usuario;
import sv.CCA.Asistencia_API.repository.AuditoriaGeneralRepository;
import sv.CCA.Asistencia_API.repository.UsuarioRepository;

@Service
public class AuditoriaGeneralService {

    private final AuditoriaGeneralRepository auditoriaRepository;
    private final UsuarioRepository usuarioRepository;

    public AuditoriaGeneralService(
            AuditoriaGeneralRepository auditoriaRepository,
            UsuarioRepository usuarioRepository) {

        this.auditoriaRepository = auditoriaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // Registrar una operación realizada por un usuario autenticado
    @Transactional
    public void registrar(
            Authentication authentication,
            String accion,
            String entidad,
            String entidadId,
            String detalle) {

        if (authentication == null || authentication.getName() == null) {
            throw new IllegalArgumentException(
                    "No se pudo identificar al usuario que realiza la operación."
            );
        }

        Usuario usuario = usuarioRepository.findByCorreo(
                authentication.getName()
        ).orElseThrow(() -> new IllegalArgumentException(
                "El usuario autenticado no existe."
        ));

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new AccessDeniedException("El usuario está inactivo.");
        }

        registrar(usuario, accion, entidad, entidadId, detalle);
    }

    // Registrar una operación cuando ya tenemos el objeto Usuario
    @Transactional
    public void registrar(
            Usuario usuario,
            String accion,
            String entidad,
            String entidadId,
            String detalle) {

        if (usuario == null || usuario.getId() == null) {
            throw new IllegalArgumentException(
                    "Debe especificarse el usuario que realiza la operación."
            );
        }

        if (accion == null || accion.isBlank()
                || entidad == null || entidad.isBlank()
                || entidadId == null || entidadId.isBlank()
                || detalle == null || detalle.isBlank()) {

            throw new IllegalArgumentException(
                    "Los datos de auditoría son obligatorios."
            );
        }

        AuditoriaGeneral auditoria = new AuditoriaGeneral();

        auditoria.setUsuario(usuario);
        auditoria.setAccion(accion);
        auditoria.setEntidad(entidad);
        auditoria.setEntidadId(entidadId);
        auditoria.setDetalle(detalle);

        auditoriaRepository.save(auditoria);
    }

    @Transactional(readOnly = true)
    public List<AuditoriaGeneralResponse> listar(
            Long usuarioId,
            String accion,
            String entidad,
            LocalDateTime fechaInicio,
            LocalDateTime fechaFin) {

        if (fechaInicio != null && fechaFin != null
                && fechaInicio.isAfter(fechaFin)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La fecha inicial no puede ser posterior a la fecha final."
            );
        }

        return auditoriaRepository.buscar(
                usuarioId,
                accion,
                entidad,
                fechaInicio,
                fechaFin
        ).stream().map(this::convertirRespuesta).toList();
    }

    private AuditoriaGeneralResponse convertirRespuesta(
            AuditoriaGeneral auditoria) {

        Usuario usuario = auditoria.getUsuario();

        return new AuditoriaGeneralResponse(
                auditoria.getId(),
                usuario.getId(),
                usuario.getNombres() + " " + usuario.getApellidos(),
                auditoria.getAccion(),
                auditoria.getEntidad(),
                auditoria.getEntidadId(),
                auditoria.getDetalle(),
                auditoria.getFecha()
        );
    }
}