
package sv.CCA.Asistencia_API.service;

import java.util.List;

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

        String nombre = solicitud.nombre().trim();
        String codigo = normalizarCodigo(solicitud.codigo());

        if (asignaturaRepository.existsByNombreIgnoreCase(nombre)) {
            throw new IllegalArgumentException(
                "Ya existe una asignatura con ese nombre."
            );
        }

        if (codigo != null && asignaturaRepository.existsByCodigoIgnoreCase(codigo)) {
            throw new IllegalArgumentException(
                "El código de la asignatura ya está registrado."
            );
        }

        Asignatura asignatura = new Asignatura();

        asignatura.setNombre(nombre);
        asignatura.setCodigo(codigo);
        asignatura.setDescripcion(normalizarDescripcion(solicitud.descripcion()));
        asignatura.setActiva(true);

        return asignaturaRepository.save(asignatura);
    }

    @Transactional
    public Asignatura actualizar(Long id, RegistroAsignaturaRequest solicitud) {

        Asignatura asignatura = asignaturaRepository.findById(id)
                .orElse(null);

        if (asignatura == null) {
            return null;
        }

        String nombre = solicitud.nombre().trim();
        String codigo = normalizarCodigo(solicitud.codigo());

        if (asignaturaRepository.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw new IllegalArgumentException(
                "Ya existe otra asignatura con ese nombre."
            );
        }

        if (codigo != null &&
                asignaturaRepository.existsByCodigoIgnoreCaseAndIdNot(codigo, id)) {
            throw new IllegalArgumentException(
                "El código de la asignatura ya está registrado."
            );
        }

        asignatura.setNombre(nombre);
        asignatura.setCodigo(codigo);
        asignatura.setDescripcion(normalizarDescripcion(solicitud.descripcion()));

        return asignaturaRepository.save(asignatura);
    }

    @Transactional
    public Asignatura desactivar(Long id) {

        Asignatura asignatura = asignaturaRepository.findById(id)
                .orElse(null);

        if (asignatura == null) {
            return null;
        }

        asignatura.setActiva(false);

        return asignaturaRepository.save(asignatura);
    }

    @Transactional
    public Asignatura activar(Long id) {

        Asignatura asignatura = asignaturaRepository.findById(id)
                .orElse(null);

        if (asignatura == null) {
            return null;
        }

        asignatura.setActiva(true);

        return asignaturaRepository.save(asignatura);
    }

    private String normalizarCodigo(String codigo) {

        if (codigo == null || codigo.isBlank()) {
            return null;
        }

        return codigo.trim();
    }

    private String normalizarDescripcion(String descripcion) {

        if (descripcion == null || descripcion.isBlank()) {
            return null;
        }

        return descripcion.trim();
    }
}