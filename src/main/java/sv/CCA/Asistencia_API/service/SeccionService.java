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

        String grado = solicitud.grado().trim();
        String nombre = solicitud.nombre().trim();

        if (seccionRepository.existsByNivelEducativo_IdAndGradoIgnoreCaseAndNombreIgnoreCase(
                solicitud.nivelEducativoId(), grado, nombre)) {
            throw new IllegalArgumentException(
                "Ya existe una sección con ese nombre para el grado y nivel educativo seleccionados."
            );
        }

        NivelEducativo nivelEducativo = nidelEducativoRepository.findById(solicitud.nivelEducativoId())
                .orElseThrow(() -> new IllegalArgumentException(
                    "El nivel educativo seleccionado no existe."
                ));

        Seccion seccion = new Seccion();
        seccion.setNivelEducativo(nivelEducativo);
        seccion.setNombre(nombre);
        seccion.setGrado(grado);
        seccion.setActivo(true);

        return seccionRepository.save(seccion);
    }
    @Transactional
    public Seccion actualizar(Long id, RegistroSeccionRequest solicitud) {

        Seccion seccion = seccionRepository.findById(id)
                .orElse(null);

        if (seccion == null) {
            return null;
        }

        String grado = solicitud.grado().trim();
        String nombre = solicitud.nombre().trim();

        if (seccionRepository.existsByNivelEducativo_IdAndGradoIgnoreCaseAndNombreIgnoreCaseAndIdNot(
                solicitud.nivelEducativoId(), grado, nombre, id)) {
            throw new IllegalArgumentException(
                "Ya existe una sección con ese nombre para el grado y nivel educativo seleccionados."
            );
        }

        NivelEducativo nivelEducativo = nidelEducativoRepository.findById(solicitud.nivelEducativoId())
                .orElseThrow(() -> new IllegalArgumentException(
                    "El nivel educativo seleccionado no existe."
                ));

        seccion.setNivelEducativo(nivelEducativo);
        seccion.setNombre(nombre);
        seccion.setGrado(grado);

        return seccionRepository.save(seccion);
    }

    @Transactional
    public Seccion desactivar(Long id) {

        Seccion seccion = seccionRepository.findById(id)
                .orElse(null);

        if (seccion == null) {
            return null;
        }

        seccion.setActivo(false);

        return seccionRepository.save(seccion);
    }

    @Transactional
    public Seccion activar(Long id) {

        Seccion seccion = seccionRepository.findById(id)
                .orElse(null);

        if (seccion == null) {
            return null;
        }

        seccion.setActivo(true);

        return seccionRepository.save(seccion);
    }
}