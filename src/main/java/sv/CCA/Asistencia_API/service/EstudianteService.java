package sv.CCA.Asistencia_API.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sv.CCA.Asistencia_API.dto.RegistroEstudianteRequest;
import sv.CCA.Asistencia_API.dto.EstudianteResponse;
import sv.CCA.Asistencia_API.entity.Estudiante;
import sv.CCA.Asistencia_API.entity.Responsable;
import sv.CCA.Asistencia_API.repository.EstudianteRepository;
import sv.CCA.Asistencia_API.repository.ResponsableRepository;

@Service
public class EstudianteService {

    private final EstudianteRepository estudianteRepository;
    private final ResponsableRepository responsableRepository;
    private final AuditoriaGeneralService auditoriaGeneralService;

    public EstudianteService(
            EstudianteRepository estudianteRepository,
            ResponsableRepository responsableRepository,
            AuditoriaGeneralService auditoriaGeneralService) {

        this.estudianteRepository = estudianteRepository;
        this.responsableRepository = responsableRepository;
        this.auditoriaGeneralService = auditoriaGeneralService;
    }

    @Transactional
    public EstudianteResponse registrar(RegistroEstudianteRequest request) {

        String nie = normalizarNie(request.getNie());

        validarNie(nie, null);

        Responsable responsable = obtenerResponsableActivo(
                request.getResponsableId());

        validarFechaNacimiento(request.getFechaNacimiento());

        Estudiante estudiante = new Estudiante();

        estudiante.setResponsable(responsable);
        estudiante.setNie(nie);
        estudiante.setNombres(request.getNombres().trim());
        estudiante.setApellidos(request.getApellidos().trim());
        estudiante.setFechaNacimiento(request.getFechaNacimiento());
        estudiante.setSexo(normalizarTexto(request.getSexo()));
        estudiante.setActivo(true);

        estudiante = estudianteRepository.save(estudiante);

        registrarAuditoria(
                "CREAR",
                estudiante,
                "Se registró al estudiante "
                        + estudiante.getNombres() + " "
                        + estudiante.getApellidos()
                        + " con NIE " + estudiante.getNie()
        );

        return convertirResponse(estudiante);
    }

    @Transactional(readOnly = true)
    public List<EstudianteResponse> listar() {

        return estudianteRepository.findAllByOrderByApellidosAscNombresAsc()
                .stream()
                .map(this::convertirResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public EstudianteResponse buscarPorId(Long id) {

        Estudiante estudiante = obtenerEstudiante(id);

        return convertirResponse(estudiante);
    }

    @Transactional
    public EstudianteResponse actualizar(Long id, RegistroEstudianteRequest request) {

        Estudiante estudiante = obtenerEstudiante(id);

        String nie = normalizarNie(request.getNie());

        validarNie(nie, id);

        Responsable responsable = obtenerResponsableActivo(
                request.getResponsableId());

        validarFechaNacimiento(request.getFechaNacimiento());

        estudiante.setResponsable(responsable);
        estudiante.setNie(nie);
        estudiante.setNombres(request.getNombres().trim());
        estudiante.setApellidos(request.getApellidos().trim());
        estudiante.setFechaNacimiento(request.getFechaNacimiento());
        estudiante.setSexo(normalizarTexto(request.getSexo()));

        estudiante = estudianteRepository.save(estudiante);

        registrarAuditoria(
                "MODIFICAR",
                estudiante,
                "Se modificaron los datos del estudiante "
                        + estudiante.getNombres() + " "
                        + estudiante.getApellidos()
                        + ", NIE: " + estudiante.getNie()
        );

        return convertirResponse(estudiante);
    }

    @Transactional
    public EstudianteResponse desactivar(Long id) {

        Estudiante estudiante = obtenerEstudiante(id);

        if (!estudiante.getActivo()) {
            throw new IllegalArgumentException(
                    "El estudiante ya está desactivado");
        }

        estudiante.setActivo(false);

        estudiante = estudianteRepository.save(estudiante);

        registrarAuditoria(
                "DESACTIVAR",
                estudiante,
                "Se desactivó al estudiante "
                        + estudiante.getNombres() + " "
                        + estudiante.getApellidos()
        );

        return convertirResponse(estudiante);
    }

    @Transactional
    public EstudianteResponse activar(Long id) {

        Estudiante estudiante = obtenerEstudiante(id);

        if (estudiante.getActivo()) {
            throw new IllegalArgumentException(
                    "El estudiante ya está activo");
        }

        // También verificamos que su responsable siga activo.
        obtenerResponsableActivo(estudiante.getResponsable().getId());

        estudiante.setActivo(true);

        estudiante = estudianteRepository.save(estudiante);

        registrarAuditoria(
                "ACTIVAR",
                estudiante,
                "Se activó al estudiante "
                        + estudiante.getNombres() + " "
                        + estudiante.getApellidos()
        );

        return convertirResponse(estudiante);
    }

    private void registrarAuditoria(
            String accion,
            Estudiante estudiante,
            String detalle) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        auditoriaGeneralService.registrar(
                authentication,
                accion,
                "ESTUDIANTE",
                estudiante.getId().toString(),
                detalle
        );
    }

    private Estudiante obtenerEstudiante(Long id) {

        return estudianteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el estudiante con ID: " + id));
    }

    private Responsable obtenerResponsableActivo(Long responsableId) {

        Responsable responsable = responsableRepository.findById(responsableId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el responsable con ID: " + responsableId));

        if (!responsable.getActivo()) {
            throw new IllegalArgumentException(
                    "El responsable seleccionado está desactivado");
        }

        return responsable;
    }

    private void validarNie(String nie, Long id) {

        boolean existe;

        if (id == null) {
            existe = estudianteRepository.existsByNieIgnoreCase(nie);
        } else {
            existe = estudianteRepository.existsByNieIgnoreCaseAndIdNot(nie, id);
        }

        if (existe) {
            throw new IllegalArgumentException(
                    "Ya existe un estudiante registrado con ese NIE");
        }
    }

    private void validarFechaNacimiento(LocalDate fechaNacimiento) {

        if (fechaNacimiento != null && fechaNacimiento.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "La fecha de nacimiento no puede ser futura");
        }
    }

    private String normalizarNie(String nie) {

        return nie.trim().toUpperCase();
    }

    private String normalizarTexto(String texto) {

        if (texto == null || texto.isBlank()) {
            return null;
        }

        return texto.trim();
    }

    private EstudianteResponse convertirResponse(Estudiante estudiante) {

        Responsable responsable = estudiante.getResponsable();

        return new EstudianteResponse(
                estudiante.getId(),
                responsable.getId(),
                responsable.getNombres(),
                responsable.getApellidos(),
                estudiante.getNie(),
                estudiante.getNombres(),
                estudiante.getApellidos(),
                estudiante.getFechaNacimiento(),
                estudiante.getSexo(),
                estudiante.getActivo(),
                estudiante.getCreadoEn(),
                estudiante.getActualizadoEn()
        );
    }
}