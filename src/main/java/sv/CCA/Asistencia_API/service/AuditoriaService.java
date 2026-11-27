package sv.CCA.Asistencia_API.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sv.CCA.Asistencia_API.dto.RegistroAuditoriaRequest;
import sv.CCA.Asistencia_API.entity.Asistencia;
import sv.CCA.Asistencia_API.entity.Auditoria;
import sv.CCA.Asistencia_API.entity.Usuario;
import sv.CCA.Asistencia_API.repository.AsistenciaRepository;
import sv.CCA.Asistencia_API.repository.AuditoriaRepository;
import sv.CCA.Asistencia_API.repository.UsuarioRepository;

@Service
public class AuditoriaService {

    private final AuditoriaRepository auditoriaRepository;
    private final AsistenciaRepository asistenciaRepository;
    private final UsuarioRepository usuarioRepository;

    public AuditoriaService(AuditoriaRepository auditoriaRepository,
                            AsistenciaRepository asistenciaRepository,
                            UsuarioRepository usuarioRepository) {
        this.auditoriaRepository = auditoriaRepository;
        this.asistenciaRepository = asistenciaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<Auditoria> listar() {
        return auditoriaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Auditoria buscarPorId(Long id) {
        return auditoriaRepository.findById(id).orElse(null);
    }

    @Transactional
    public Auditoria guardar(RegistroAuditoriaRequest solicitud) {

        Asistencia asistencia = asistenciaRepository.findById(solicitud.asistenciaId())
                .orElseThrow(() -> new IllegalArgumentException("Asistencia seleccionado no existe."));
        
        Usuario usuario = usuarioRepository.findById(solicitud.usuarioId())
                .orElseThrow(() -> new IllegalArgumentException("Usuario seleccionado no existe."));
        

        Auditoria auditoria = new Auditoria();
        auditoria.setAsistencia(asistencia);;
        auditoria.setEstadoAnterior(solicitud.estadoAnterior());
        auditoria.setEstadoNuevo(solicitud.estadoNuevo());
        auditoria.setObservacionAnterior(solicitud.observacionAnterior());
        auditoria.setObservacionNueva(solicitud.observacionNueva());
        auditoria.setMotivoCambio(solicitud.motivo());
        auditoria.setCambiadoPor(usuario);

        return auditoriaRepository.save(auditoria);
    }
}