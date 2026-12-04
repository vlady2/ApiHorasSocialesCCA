/*package sv.CCA.Asistencia_API.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sv.CCA.Asistencia_API.dto.RegistroAudGeneralRequest;
import sv.CCA.Asistencia_API.entity.AudGeneral;
import sv.CCA.Asistencia_API.entity.Usuario;
import sv.CCA.Asistencia_API.repository.AudGeneralRepository;
import sv.CCA.Asistencia_API.repository.UsuarioRepository;

@Service
public class AudGeneralService {

    private final AudGeneralRepository audGeneralRepository;
    private final UsuarioRepository usuarioRepository;

    public AudGeneralService(AudGeneralRepository audGeneralRepository,
                            UsuarioRepository usuarioRepository) {
        this.audGeneralRepository = audGeneralRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<AudGeneral> listar() {
        return audGeneralRepository.findAll();
    }

    @Transactional(readOnly = true)
    public AudGeneral buscarPorId(Long id) {
        return audGeneralRepository.findById(id).orElse(null);
    }

    @Transactional
    public AudGeneral guardar(RegistroAudGeneralRequest solicitud) {

        Usuario usuario = usuarioRepository.findById(solicitud.usuarioId())
                .orElseThrow(() -> new IllegalArgumentException("El usuario seleccionado no existe."));
        
        AudGeneral audGeneral = new AudGeneral();
        audGeneral.setUsuario(usuario);
        audGeneral.setAccion(solicitud.accion());
        audGeneral.setEntidad(solicitud.entidad());
        audGeneral.setEntidadId(solicitud.entidadId());
        audGeneral.setDetalle(solicitud.detalle());

        return audGeneralRepository.save(audGeneral);
    }
}*/