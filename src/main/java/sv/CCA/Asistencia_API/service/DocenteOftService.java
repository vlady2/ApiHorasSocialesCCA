package sv.CCA.Asistencia_API.service;

import java.time.LocalDate;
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

    public DocenteOftService(
            DocenteOftRepository docenteOftRepository,
            UsuarioRepository usuarioRepository,
            OfertaAsgRepository ofertaAsgRepository) {

        this.docenteOftRepository = docenteOftRepository;
        this.usuarioRepository = usuarioRepository;
        this.ofertaAsgRepository = ofertaAsgRepository;
    }

    // Listar todas las asignaciones
    @Transactional(readOnly = true)
    public List<DocenteOft> listar() {
        return docenteOftRepository.findAll();
    }

    // Buscar una asignación por ID
    @Transactional(readOnly = true)
    public DocenteOft buscarPorId(Long id) {
        return docenteOftRepository.findById(id).orElse(null);
    }

    // Registrar una asignación
    @Transactional
    public DocenteOft guardar(RegistroDocenteOftRequest solicitud) {

        Usuario usuario = buscarUsuario(solicitud.usuarioId());
        OfertaAsg oferta = buscarOferta(solicitud.ofertaId());

        validarDocenteActivo(usuario);
        validarOfertaActiva(oferta);
        validarOfertaBachillerato(oferta);

        boolean existe =
            docenteOftRepository.existsByUsuario_IdAndOferta_Id(
                solicitud.usuarioId(),
                solicitud.ofertaId()
            );

        if (existe) {
            throw new IllegalArgumentException(
                "Este docente ya tiene un registro de asignación para esta oferta. "
                + "Si está desactivado, debe reactivarlo."
            );
        }

        DocenteOft asignacion = new DocenteOft();

        asignacion.setUsuario(usuario);
        asignacion.setOferta(oferta);
        asignacion.setFechaAsignacion(LocalDate.now());
        asignacion.setActivo(true);

        return docenteOftRepository.save(asignacion);
    }

    // Actualizar una asignación
    @Transactional
    public DocenteOft actualizar(
            Long id,
            RegistroDocenteOftRequest solicitud) {

        DocenteOft asignacion = buscarPorId(id);

        if (asignacion == null) {
            return null;
        }

        Usuario usuario = buscarUsuario(solicitud.usuarioId());
        OfertaAsg oferta = buscarOferta(solicitud.ofertaId());

        validarDocenteActivo(usuario);
        validarOfertaActiva(oferta);
        validarOfertaBachillerato(oferta);

        boolean duplicada =
            docenteOftRepository
                .existsByUsuario_IdAndOferta_IdAndIdNot(
                    solicitud.usuarioId(),
                    solicitud.ofertaId(),
                    id
                );

        if (duplicada) {
            throw new IllegalArgumentException(
                "Este docente ya tiene una asignación para esta oferta."
            );
        }

        asignacion.setUsuario(usuario);
        asignacion.setOferta(oferta);

        // Se conserva la fecha original de asignación
        return docenteOftRepository.save(asignacion);
    }

    // Desactivar una asignación
    @Transactional
    public DocenteOft desactivar(Long id) {

        DocenteOft asignacion = buscarPorId(id);

        if (asignacion == null) {
            return null;
        }

        asignacion.setActivo(false);

        return docenteOftRepository.save(asignacion);
    }

    // Activar una asignación
    @Transactional
    public DocenteOft activar(Long id) {

        DocenteOft asignacion = buscarPorId(id);

        if (asignacion == null) {
            return null;
        }

        validarDocenteActivo(asignacion.getUsuario());
        validarOfertaActiva(asignacion.getOferta());
        validarOfertaBachillerato(asignacion.getOferta());

        boolean duplicada =
            docenteOftRepository
                .existsByUsuario_IdAndOferta_IdAndIdNot(
                    asignacion.getUsuario().getId(),
                    asignacion.getOferta().getId(),
                    id
                );

        if (duplicada) {
            throw new IllegalArgumentException(
                "No se puede activar esta asignación porque el docente "
                + "ya tiene un registro para esta oferta."
            );
        }

        asignacion.setActivo(true);

        return docenteOftRepository.save(asignacion);
    }

    // Buscar usuario por ID
    private Usuario buscarUsuario(Long id) {

        return usuarioRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException(
                "El usuario seleccionado no existe."
            ));
    }

    // Buscar oferta por ID
    private OfertaAsg buscarOferta(Long id) {

        return ofertaAsgRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException(
                "La oferta de asignatura seleccionada no existe."
            ));
    }

    // Validar que el usuario sea un docente activo
    private void validarDocenteActivo(Usuario usuario) {

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new IllegalArgumentException(
                "No se puede asignar un usuario inactivo."
            );
        }

        if (usuario.getRol() == null
                || !"DOCENTE".equalsIgnoreCase(usuario.getRol().getNombre())) {

            throw new IllegalArgumentException(
                "El usuario seleccionado no tiene el rol DOCENTE."
            );
        }
    }

    // Validar que la oferta esté activa
    private void validarOfertaActiva(OfertaAsg oferta) {

        if (!Boolean.TRUE.equals(oferta.getActiva())) {
            throw new IllegalArgumentException(
                "No se puede utilizar una oferta de asignatura inactiva."
            );
        }
    }

    // Validar que la oferta pertenezca a Bachillerato
    private void validarOfertaBachillerato(OfertaAsg oferta) {

        if (oferta.getSeccion() == null
                || oferta.getSeccion().getNivelEducativo() == null
                || oferta.getSeccion().getNivelEducativo().getNombre() == null) {

            throw new IllegalArgumentException(
                "La oferta no tiene una sección o nivel educativo válido."
            );
        }

        String nivel = oferta.getSeccion()
                .getNivelEducativo()
                .getNombre()
                .trim();

        if (!"Bachillerato".equalsIgnoreCase(nivel)) {
            throw new IllegalArgumentException(
                "Solo se pueden asignar docentes por asignatura a secciones de Bachillerato."
            );
        }
    }
}