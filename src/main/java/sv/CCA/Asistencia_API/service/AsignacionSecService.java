package sv.CCA.Asistencia_API.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sv.CCA.Asistencia_API.dto.RegistroAsignacionSecRequest;
import sv.CCA.Asistencia_API.entity.AsignacionSec;
import sv.CCA.Asistencia_API.entity.PeriodoEscolar;
import sv.CCA.Asistencia_API.entity.Seccion;
import sv.CCA.Asistencia_API.entity.Usuario;
import sv.CCA.Asistencia_API.repository.AsignacionSecRepository;
import sv.CCA.Asistencia_API.repository.PeriodoEscolarRepository;
import sv.CCA.Asistencia_API.repository.SeccionRepository;
import sv.CCA.Asistencia_API.repository.UsuarioRepository;

@Service
public class AsignacionSecService {

    private final AsignacionSecRepository asignacionSecRepository;
    private final UsuarioRepository usuarioRepository;
    private final SeccionRepository seccionRepository;
    private final PeriodoEscolarRepository periodoEscolarRepository;

    public AsignacionSecService(AsignacionSecRepository asignacionSecRepository,
                            UsuarioRepository usuarioRepository,
                            SeccionRepository seccionRepository,
                            PeriodoEscolarRepository periodoEscolarRepository) {
        this.asignacionSecRepository = asignacionSecRepository;
        this.usuarioRepository = usuarioRepository;
        this.seccionRepository = seccionRepository;
        this.periodoEscolarRepository = periodoEscolarRepository;
    }

    @Transactional(readOnly = true)
    public List<AsignacionSec> listar() {
        return asignacionSecRepository.findAll();
    }

    @Transactional(readOnly = true)
    public AsignacionSec buscarPorId(Long id) {
        return asignacionSecRepository.findById(id).orElse(null);
    }

    @Transactional
    public AsignacionSec guardar(RegistroAsignacionSecRequest solicitud) {

        Usuario usuario = usuarioRepository.findById(solicitud.usuarioId())
                .orElseThrow(() -> new IllegalArgumentException("El profesor seleccionado no existe."));
        
        Seccion seccion = seccionRepository.findById(solicitud.seccionId())
                .orElseThrow(() -> new IllegalArgumentException("La seccion seleccionado no existe."));
        
        PeriodoEscolar periodoEscolar = periodoEscolarRepository.findById(solicitud.periodoId())
                .orElseThrow(() -> new IllegalArgumentException("El periodo seleccionado no existe."));

        AsignacionSec aSec = new AsignacionSec();
        aSec.setUsuario(usuario);;
        aSec.setSeccion(seccion);
        aSec.setPEScolar(periodoEscolar);
        aSec.setFechaAsginacion(solicitud.fechaAsignacion());
        aSec.setActivo(true);

        return asignacionSecRepository.save(aSec);
    }
}