package sv.CCA.Asistencia_API.service;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sv.CCA.Asistencia_API.dto.RegistroSeccionRequest;
import sv.CCA.Asistencia_API.entity.NivelEducativo;
import sv.CCA.Asistencia_API.entity.Seccion;
import sv.CCA.Asistencia_API.repository.NidelEducativoRepository;
import sv.CCA.Asistencia_API.repository.SeccionRepository;

@Service
public class SeccionService {

    private final SeccionRepository seccionRepository;
    private final NidelEducativoRepository nidelEducativoRepository;

    public SeccionService(SeccionRepository seccionRepository,
                          NidelEducativoRepository nidelEducativoRepository) {
        this.seccionRepository = seccionRepository;
        this.nidelEducativoRepository = nidelEducativoRepository;
    }

    @Transactional(readOnly = true)
    public List<Seccion> listar() {
        return seccionRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Seccion buscarPorId(Long id) {
        return seccionRepository.findById(id).orElse(null);
    }

    @Transactional
    public Seccion guardar(RegistroSeccionRequest solicitud) {
        String grado = solicitud.grado().trim().toLowerCase(Locale.ROOT);

        if (seccionRepository.existsByGrado(grado)) {
            throw new IllegalArgumentException("El grado ya está registrado.");
        }

        NivelEducativo nivelEducativo = nidelEducativoRepository.findById(solicitud.nivelEducativoId())
                .orElseThrow(() -> new IllegalArgumentException("El nivel educativo seleccionado no existe."));

        Seccion seccion = new Seccion();
        seccion.setNivelEducativo(nivelEducativo);
        seccion.setNombre(solicitud.nombre().trim());
        seccion.setGrado(solicitud.grado().trim());
        seccion.setActivo(true);

        return seccionRepository.save(seccion);
    }
}