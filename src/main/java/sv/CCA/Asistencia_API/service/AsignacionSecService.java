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
    public List<AsignacionSec> listar() {
        return asignacionRepository.findAll();
    }

    // BUSCAR ASIGNACION POR ID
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

        if (asignacionRepository.existsByUsuario_IdAndSeccion_IdAndPeriodo_Id(
                usuario.getId(), seccion.getId(), periodo.getId())) {

            throw new IllegalArgumentException(
                "Este docente ya tiene una asignación registrada para esta sección y período escolar."
            );
        }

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

        if (asignacionRepository
                .existsByUsuario_IdAndSeccion_IdAndPeriodo_IdAndIdNot(
                    usuario.getId(),
                    seccion.getId(),
                    periodo.getId(),
                    id
                )) {

            throw new IllegalArgumentException(
                "Ya existe otra asignación con ese docente, sección y período escolar."
            );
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

        asignacion.setActivo(true);

        return asignacionRepository.save(asignacion);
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