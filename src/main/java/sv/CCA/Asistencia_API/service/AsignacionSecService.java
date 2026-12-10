package sv.CCA.Asistencia_API.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sv.CCA.Asistencia_API.dto.RegistroAsignacionSecRequest;
import sv.CCA.Asistencia_API.entity.AsignacionSec;
import sv.CCA.Asistencia_API.entity.Usuario;
import sv.CCA.Asistencia_API.entity.Seccion;
import sv.CCA.Asistencia_API.entity.PeriodoEscolar;
import sv.CCA.Asistencia_API.repository.AsignacionSecRepository;
import sv.CCA.Asistencia_API.repository.UsuarioRepository;
import sv.CCA.Asistencia_API.repository.SeccionRepository;
import sv.CCA.Asistencia_API.repository.PeriodoEscolarRepository;

@Service
public class AsignacionSecService {

    private final AsignacionSecRepository asignacionRepository;
    private final UsuarioRepository usuarioRepository;
    private final SeccionRepository seccionRepository;
    private final PeriodoEscolarRepository periodoRepository;

    public AsignacionSecService(
            AsignacionSecRepository asignacionRepository,
            UsuarioRepository usuarioRepository,
            SeccionRepository seccionRepository,
            PeriodoEscolarRepository periodoRepository) {

        this.asignacionRepository = asignacionRepository;
        this.usuarioRepository = usuarioRepository;
        this.seccionRepository = seccionRepository;
        this.periodoRepository = periodoRepository;
    }

    // LISTAR TODAS LAS ASIGNACIONES
    @Transactional(readOnly = true)
    public List<AsignacionSec> listar() {
        return asignacionRepository.findAll();
    }

    // BUSCAR ASIGNACION POR ID
    @Transactional(readOnly = true)
    public AsignacionSec buscarPorId(Long id) {
        return asignacionRepository.findById(id).orElse(null);
    }

    // REGISTRAR ASIGNACION
    @Transactional
    public AsignacionSec guardar(RegistroAsignacionSecRequest solicitud) {

        Usuario usuario = buscarDocente(solicitud.usuarioId());
        Seccion seccion = buscarSeccion(solicitud.seccionId());
        PeriodoEscolar periodo = buscarPeriodo(solicitud.periodoId());

        validarDocente(usuario);
        validarSeccion(seccion);
        validarPeriodo(periodo);

        validarUnicoDocenteActivo(seccion, periodo, null);

        AsignacionSec asignacion = new AsignacionSec();

        asignacion.setUsuario(usuario);
        asignacion.setSeccion(seccion);
        asignacion.setPeriodo(periodo);
        asignacion.setFechaAsignacion(LocalDate.now());
        asignacion.setActivo(true);

        return asignacionRepository.save(asignacion);
    }

    // ACTUALIZAR ASIGNACION
    @Transactional
    public AsignacionSec actualizar(
            Long id,
            RegistroAsignacionSecRequest solicitud) {

        AsignacionSec asignacion = buscarPorId(id);

        if (asignacion == null) {
            return null;
        }

        Usuario usuario = buscarDocente(solicitud.usuarioId());
        Seccion seccion = buscarSeccion(solicitud.seccionId());
        PeriodoEscolar periodo = buscarPeriodo(solicitud.periodoId());

        validarDocente(usuario);
        validarSeccion(seccion);
        validarPeriodo(periodo);

        if (Boolean.TRUE.equals(asignacion.getActivo())) {
            validarUnicoDocenteActivo(seccion, periodo, id);
        }

        asignacion.setUsuario(usuario);
        asignacion.setSeccion(seccion);
        asignacion.setPeriodo(periodo);

        return asignacionRepository.save(asignacion);
    }

    // DESACTIVAR ASIGNACION
    @Transactional
    public AsignacionSec desactivar(Long id) {

        AsignacionSec asignacion = buscarPorId(id);

        if (asignacion == null) {
            return null;
        }

        asignacion.setActivo(false);

        return asignacionRepository.save(asignacion);
    }

    // ACTIVAR ASIGNACION
    @Transactional
    public AsignacionSec activar(Long id) {

        AsignacionSec asignacion = buscarPorId(id);

        if (asignacion == null) {
            return null;
        }

        validarDocente(asignacion.getUsuario());
        validarSeccion(asignacion.getSeccion());
        validarPeriodo(asignacion.getPeriodo());

        validarUnicoDocenteActivo(
            asignacion.getSeccion(),
            asignacion.getPeriodo(),
            id
        );

        asignacion.setActivo(true);

        return asignacionRepository.save(asignacion);
    }

    // VALIDAR QUE SOLO EXISTA UN DOCENTE ACTIVO POR SECCION
    private void validarUnicoDocenteActivo(
            Seccion seccion,
            PeriodoEscolar periodo,
            Long idExcluir) {

        boolean existeOtroDocente;

        if (idExcluir == null) {

            existeOtroDocente =
                asignacionRepository.existsBySeccion_IdAndPeriodo_IdAndActivoTrue(
                    seccion.getId(),
                    periodo.getId()
                );

        } else {

            existeOtroDocente =
                asignacionRepository
                    .existsBySeccion_IdAndPeriodo_IdAndActivoTrueAndIdNot(
                        seccion.getId(),
                        periodo.getId(),
                        idExcluir
                    );
        }

        if (existeOtroDocente) {
            throw new IllegalArgumentException(
                "Esta sección ya tiene un maestro guía activo para el período escolar seleccionado. "
                + "Primero debe desactivar la asignación anterior."
            );
        }
    }

    // BUSCAR DOCENTE
    private Usuario buscarDocente(Long id) {

        return usuarioRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException(
                "No se encontró el usuario seleccionado."
            ));
    }

    // BUSCAR SECCION
    private Seccion buscarSeccion(Long id) {

        return seccionRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException(
                "No se encontró la sección seleccionada."
            ));
    }

    // BUSCAR PERIODO ESCOLAR
    private PeriodoEscolar buscarPeriodo(Long id) {

        return periodoRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException(
                "No se encontró el período escolar seleccionado."
            ));
    }

    // VALIDAR DOCENTE
    private void validarDocente(Usuario usuario) {

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new IllegalArgumentException(
                "No se puede asignar un usuario que está inactivo."
            );
        }

        if (usuario.getRol() == null ||
                !"DOCENTE".equalsIgnoreCase(usuario.getRol().getNombre())) {

            throw new IllegalArgumentException(
                "El usuario seleccionado no tiene el rol DOCENTE."
            );
        }
    }

    // VALIDAR SECCION
    private void validarSeccion(Seccion seccion) {

        if (!Boolean.TRUE.equals(seccion.getActivo())) {
            throw new IllegalArgumentException(
                "No se puede asignar una sección que está inactiva."
            );
        }

        if (seccion.getNivelEducativo() == null
                || seccion.getNivelEducativo().getNombre() == null) {

            throw new IllegalArgumentException(
                "La sección no tiene un nivel educativo válido."
            );
        }

        String nivel = seccion.getNivelEducativo()
                .getNombre()
                .trim();

        if (!"Parvularia".equalsIgnoreCase(nivel)
                && !"Tercer Ciclo".equalsIgnoreCase(nivel)) {

            throw new IllegalArgumentException(
                "Las asignaciones de maestro guía solamente están permitidas "
                + "para Parvularia y Tercer Ciclo."
            );
        }
    }

    // VALIDAR PERIODO
    private void validarPeriodo(PeriodoEscolar periodo) {

        if (!Boolean.TRUE.equals(periodo.getActivo())) {
            throw new IllegalArgumentException(
                "No se puede realizar una asignación en un período escolar inactivo."
            );
        }
    }
}