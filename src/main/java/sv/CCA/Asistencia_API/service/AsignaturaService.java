package sv.CCA.Asistencia_API.service;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sv.CCA.Asistencia_API.dto.RegistroAsignaturaRequest;
import sv.CCA.Asistencia_API.entity.Asignatura;
import sv.CCA.Asistencia_API.repository.AsignaturaRepository;

@Service
public class AsignaturaService {

    private final AsignaturaRepository asignaturaRepository;

    public AsignaturaService(AsignaturaRepository asignaturaRepository) {
        this.asignaturaRepository = asignaturaRepository;
    }

    @Transactional(readOnly = true)
    public List<Asignatura> listar() {
        return asignaturaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Asignatura buscarPorId(Long id) {
        return asignaturaRepository.findById(id).orElse(null);
    }

    @Transactional
    public Asignatura guardar(RegistroAsignaturaRequest solicitud) {
        String nombre = solicitud.nombre().trim().toLowerCase(Locale.ROOT);

        if (asignaturaRepository.existsByNombre(nombre)) {
            throw new IllegalArgumentException("El nombre ya está registrado.");
        }

        Asignatura asignatura = new Asignatura();
        asignatura.setNombre(nombre);
        asignatura.setCodigo(solicitud.codigo() == null || solicitud.codigo().isBlank() ? null : solicitud.codigo().trim());
        asignatura.setDescripcion(solicitud.descripcion());
        asignatura.setActiva(true);

        return asignaturaRepository.save(asignatura);
    }
}
