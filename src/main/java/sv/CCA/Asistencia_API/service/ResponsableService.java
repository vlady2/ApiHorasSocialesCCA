package sv.CCA.Asistencia_API.service;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sv.CCA.Asistencia_API.dto.RegistroResponsableRequest;
import sv.CCA.Asistencia_API.dto.ResponsableResponse;
import sv.CCA.Asistencia_API.entity.Responsable;
import sv.CCA.Asistencia_API.repository.ResponsableRepository;

@Service
public class ResponsableService {

    private final ResponsableRepository responsableRepository;
    private final AuditoriaGeneralService auditoriaGeneralService;

    public ResponsableService(
            ResponsableRepository responsableRepository,
            AuditoriaGeneralService auditoriaGeneralService) {

        this.responsableRepository = responsableRepository;
        this.auditoriaGeneralService = auditoriaGeneralService;
    }

    @Transactional
    public ResponsableResponse registrar(RegistroResponsableRequest request) {

        String correo = normalizarCorreo(request.getCorreo());

        validarCorreo(correo, null);

        Responsable responsable = new Responsable();

        responsable.setNombres(request.getNombres().trim());
        responsable.setApellidos(request.getApellidos().trim());
        responsable.setParentesco(normalizarTexto(request.getParentesco()));
        responsable.setTelefono(request.getTelefono().trim());
        responsable.setCorreo(correo);
        responsable.setActivo(true);

        responsable = responsableRepository.save(responsable);

        registrarAuditoria(
                "CREAR",
                responsable,
                "Se registró al responsable "
                        + responsable.getNombres() + " "
                        + responsable.getApellidos()
        );

        return convertirResponse(responsable);
    }

    @Transactional(readOnly = true)
    public List<ResponsableResponse> listar() {

        return responsableRepository.findAllByOrderByApellidosAscNombresAsc()
                .stream()
                .map(this::convertirResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ResponsableResponse buscarPorId(Long id) {

        Responsable responsable = obtenerResponsable(id);

        return convertirResponse(responsable);
    }

    @Transactional
    public ResponsableResponse actualizar(Long id, RegistroResponsableRequest request) {

        Responsable responsable = obtenerResponsable(id);

        String correo = normalizarCorreo(request.getCorreo());

        validarCorreo(correo, id);

        responsable.setNombres(request.getNombres().trim());
        responsable.setApellidos(request.getApellidos().trim());
        responsable.setParentesco(normalizarTexto(request.getParentesco()));
        responsable.setTelefono(request.getTelefono().trim());
        responsable.setCorreo(correo);

        responsable = responsableRepository.save(responsable);

        registrarAuditoria(
                "MODIFICAR",
                responsable,
                "Se modificaron los datos del responsable "
                        + responsable.getNombres() + " "
                        + responsable.getApellidos()
        );

        return convertirResponse(responsable);
    }

    @Transactional
    public ResponsableResponse desactivar(Long id) {

        Responsable responsable = obtenerResponsable(id);

        if (!responsable.getActivo()) {
            throw new IllegalArgumentException("El responsable ya está desactivado");
        }

        responsable.setActivo(false);

        responsable = responsableRepository.save(responsable);

        registrarAuditoria(
                "DESACTIVAR",
                responsable,
                "Se desactivó al responsable "
                        + responsable.getNombres() + " "
                        + responsable.getApellidos()
        );

        return convertirResponse(responsable);
    }

    @Transactional
    public ResponsableResponse activar(Long id) {

        Responsable responsable = obtenerResponsable(id);

        if (responsable.getActivo()) {
            throw new IllegalArgumentException("El responsable ya está activo");
        }

        responsable.setActivo(true);

        responsable = responsableRepository.save(responsable);

        registrarAuditoria(
                "ACTIVAR",
                responsable,
                "Se activó al responsable "
                        + responsable.getNombres() + " "
                        + responsable.getApellidos()
        );

        return convertirResponse(responsable);
    }

    private void registrarAuditoria(
            String accion,
            Responsable responsable,
            String detalle) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        auditoriaGeneralService.registrar(
                authentication,
                accion,
                "RESPONSABLE",
                responsable.getId().toString(),
                detalle
        );
    }

    private Responsable obtenerResponsable(Long id) {

        return responsableRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el responsable con ID: " + id));
    }

    private void validarCorreo(String correo, Long id) {

        if (correo == null) {
            return;
        }

        boolean existe;

        if (id == null) {
            existe = responsableRepository.existsByCorreoIgnoreCase(correo);
        } else {
            existe = responsableRepository.existsByCorreoIgnoreCaseAndIdNot(correo, id);
        }

        if (existe) {
            throw new IllegalArgumentException(
                    "Ya existe un responsable registrado con ese correo electrónico");
        }
    }

    private String normalizarCorreo(String correo) {

        if (correo == null || correo.isBlank()) {
            return null;
        }

        return correo.trim().toLowerCase();
    }

    private String normalizarTexto(String texto) {

        if (texto == null || texto.isBlank()) {
            return null;
        }

        return texto.trim();
    }

    private ResponsableResponse convertirResponse(Responsable responsable) {

        return new ResponsableResponse(
                responsable.getId(),
                responsable.getNombres(),
                responsable.getApellidos(),
                responsable.getParentesco(),
                responsable.getTelefono(),
                responsable.getCorreo(),
                responsable.getActivo(),
                responsable.getCreadoEn()
        );
    }
}