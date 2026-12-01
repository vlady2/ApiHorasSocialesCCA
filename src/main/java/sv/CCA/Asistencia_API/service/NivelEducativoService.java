package sv.CCA.Asistencia_API.service;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sv.CCA.Asistencia_API.dto.RegistroNivelEducativoRequest;
import sv.CCA.Asistencia_API.entity.NivelEducativo;
import sv.CCA.Asistencia_API.repository.NidelEducativoRepository;

@Service
public class NivelEducativoService {

    private final NidelEducativoRepository nivelEducativoRepository;

    public NivelEducativoService(NidelEducativoRepository nivelEducativoRepository) {
        this.nivelEducativoRepository = nivelEducativoRepository;
    }

    @Transactional(readOnly = true)
    public List<NivelEducativo> listar() {
        return nivelEducativoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public NivelEducativo buscarPorId(Long id) {
        return nivelEducativoRepository.findById(id).orElse(null);
    }

    @Transactional
    public NivelEducativo guardar(RegistroNivelEducativoRequest solicitud) {
        String nombre = solicitud.nombre().trim().toLowerCase(Locale.ROOT);

        if (nivelEducativoRepository.existsByNombre(nombre)) {
            throw new IllegalArgumentException("El nombre ya esta registrado.");
        }

        NivelEducativo pNivel = new NivelEducativo();
        pNivel.setNombre(nombre);
        pNivel.setDescripcion(solicitud.descripcion());

        return nivelEducativoRepository.save(pNivel);
    }

    @Transactional
    public NivelEducativo actualizar(Long id, RegistroNivelEducativoRequest solicitud) {

        NivelEducativo pNivel = buscarPorId(id);

        if (pNivel == null) {
            return null;
        }

        String nombre = solicitud.nombre().trim().toLowerCase(Locale.ROOT);

        if (nivelEducativoRepository.existsByNombreAndIdNot(nombre, id)) {
            throw new IllegalArgumentException("El nombre ya esta registrado.");
        }

        pNivel.setNombre(nombre);
        pNivel.setDescripcion(solicitud.descripcion());

        return nivelEducativoRepository.save(pNivel);
    }
}