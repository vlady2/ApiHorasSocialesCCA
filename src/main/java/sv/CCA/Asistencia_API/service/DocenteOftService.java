package sv.CCA.Asistencia_API.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sv.CCA.Asistencia_API.dto.RegistroDocenteOftRequest;
import sv.CCA.Asistencia_API.entity.DocenteOft;
import sv.CCA.Asistencia_API.entity.OfertaAsg;
import sv.CCA.Asistencia_API.entity.Usuario;
import sv.CCA.Asistencia_API.repository.DocenteOftRepository;
import sv.CCA.Asistencia_API.repository.OfertaAsgRepository;
import sv.CCA.Asistencia_API.repository.UsuarioRepository;

@Service
public class DocenteOftService {

    private final DocenteOftRepository docenteOftRepository;
    private final UsuarioRepository usuarioRepository;
    private final OfertaAsgRepository ofertaAsgRepository;

    public DocenteOftService(DocenteOftRepository docenteOftRepository,
                            UsuarioRepository usuarioRepository,
                            OfertaAsgRepository ofertaAsgRepository) {
        this.docenteOftRepository = docenteOftRepository;
        this.usuarioRepository = usuarioRepository;
        this.ofertaAsgRepository = ofertaAsgRepository;
    }

    @Transactional(readOnly = true)
    public List<DocenteOft> listar() {
        return docenteOftRepository.findAll();
    }

    @Transactional(readOnly = true)
    public DocenteOft buscarPorId(Long id) {
        return docenteOftRepository.findById(id).orElse(null);
    }

    @Transactional
    public DocenteOft guardar(RegistroDocenteOftRequest solicitud) {

        Usuario usuario = usuarioRepository.findById(solicitud.usuarioId())
                .orElseThrow(() -> new IllegalArgumentException("El profesor seleccionado no existe."));
        
        OfertaAsg ofertaAsg = ofertaAsgRepository.findById(solicitud.ofertaId())
                .orElseThrow(() -> new IllegalArgumentException("La seccion seleccionado no existe."));

        DocenteOft dOft = new DocenteOft();
        dOft.setUsuario(usuario);
        dOft.setOfertaAsg(ofertaAsg);
        dOft.setFechaAsg(solicitud.fechaAsignacion());
        dOft.setActivo(true);

        return docenteOftRepository.save(dOft);
    }
}