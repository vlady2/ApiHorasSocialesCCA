package sv.CCA.Asistencia_API.service;

import java.util.List;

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

    // REGISTRAR SECCION
    @Transactional
    public Seccion guardar(RegistroSeccionRequest solicitud) {

        String grado = validarTexto(solicitud.grado(), "El grado");
        String nombre = validarTexto(solicitud.nombre(), "El nombre de la sección");

        NivelEducativo nivelEducativo = buscarNivel(solicitud.nivelEducativoId());

        validarNivelEducativo(nivelEducativo);

        if (seccionRepository.existsByNivelEducativo_IdAndGradoIgnoreCaseAndNombreIgnoreCase(
                nivelEducativo.getId(), grado, nombre)) {

            throw new IllegalArgumentException(
                "Ya existe una sección con ese nombre para el grado y nivel educativo seleccionados."
            );
        }

        Seccion seccion = new Seccion();
        seccion.setNivelEducativo(nivelEducativo);
        seccion.setNombre(nombre);
        seccion.setGrado(grado);
        seccion.setActivo(true);

        return seccionRepository.save(seccion);
    }

    // ACTUALIZAR SECCION
    @Transactional
    public Seccion actualizar(Long id, RegistroSeccionRequest solicitud) {

        Seccion seccion = seccionRepository.findById(id)
                .orElse(null);

        if (seccion == null) {
            return null;
        }

        String grado = validarTexto(solicitud.grado(), "El grado");
        String nombre = validarTexto(solicitud.nombre(), "El nombre de la sección");

        NivelEducativo nivelEducativo = buscarNivel(solicitud.nivelEducativoId());

        validarNivelEducativo(nivelEducativo);

        if (seccionRepository.existsByNivelEducativo_IdAndGradoIgnoreCaseAndNombreIgnoreCaseAndIdNot(
                nivelEducativo.getId(), grado, nombre, id)) {

            throw new IllegalArgumentException(
                "Ya existe una sección con ese nombre para el grado y nivel educativo seleccionados."
            );
        }

        seccion.setNivelEducativo(nivelEducativo);
        seccion.setNombre(nombre);
        seccion.setGrado(grado);

        return seccionRepository.save(seccion);
    }

    // DESACTIVAR SECCION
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

    // ACTIVAR SECCION
    @Transactional
    public Seccion activar(Long id) {

        Seccion seccion = seccionRepository.findById(id)
                .orElse(null);

        if (seccion == null) {
            return null;
        }

        validarNivelEducativo(seccion.getNivelEducativo());

        if (seccionRepository.existsByNivelEducativo_IdAndGradoIgnoreCaseAndNombreIgnoreCaseAndIdNot(
                seccion.getNivelEducativo().getId(),
                seccion.getGrado(),
                seccion.getNombre(),
                id)) {

            throw new IllegalArgumentException(
                "No se puede activar la sección porque ya existe otra sección con el mismo nombre, grado y nivel educativo."
            );
        }

        seccion.setActivo(true);

        return seccionRepository.save(seccion);
    }

    // BUSCAR NIVEL EDUCATIVO
    private NivelEducativo buscarNivel(Long nivelEducativoId) {

        return nidelEducativoRepository.findById(nivelEducativoId)
                .orElseThrow(() -> new IllegalArgumentException(
                    "El nivel educativo seleccionado no existe."
                ));
    }

    // VALIDAR NIVEL EDUCATIVO
    private void validarNivelEducativo(NivelEducativo nivelEducativo) {

        if (nivelEducativo == null || nivelEducativo.getNombre() == null) {
            throw new IllegalArgumentException(
                "El nivel educativo seleccionado no es válido."
            );
        }

        String nombreNivel = nivelEducativo.getNombre().trim();

        if (!nombreNivel.equalsIgnoreCase("Parvularia")
                && !nombreNivel.equalsIgnoreCase("Tercer Ciclo")
                && !nombreNivel.equalsIgnoreCase("Bachillerato")) {

            throw new IllegalArgumentException(
                "El nivel educativo no está habilitado para registrar secciones."
            );
        }
    }

    // VALIDAR TEXTOS
    private String validarTexto(String valor, String campo) {

        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(
                campo + " es obligatorio."
            );
        }

        return valor.trim();
    }
}