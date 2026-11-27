package sv.CCA.Asistencia_API.service;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sv.CCA.Asistencia_API.dto.RegistroResponsableRequest;
import sv.CCA.Asistencia_API.entity.Responsable;
import sv.CCA.Asistencia_API.repository.ResponsableRepository;

@Service
public class ResponsableService {

    private final ResponsableRepository responsableRepository;

    public ResponsableService(ResponsableRepository responsableRepository) {
        this.responsableRepository = responsableRepository;
    }

    @Transactional(readOnly = true)
    public List<Responsable> listar() {
        return responsableRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Responsable buscarPorId(Long id) {
        return responsableRepository.findById(id).orElse(null);
    }

    @Transactional
    public Responsable guardar(RegistroResponsableRequest solicitud) {
        String correo = solicitud.correo().trim().toLowerCase(Locale.ROOT);

        if (responsableRepository.existsByCorreo(correo)) {
            throw new IllegalArgumentException("El correo ya está registrado.");
        }

        Responsable responsable = new Responsable();
        responsable.setNombres(solicitud.nombres().trim());
        responsable.setApellidos(solicitud.apellidos().trim());
        responsable.setParentesco(solicitud.parentesco().trim());
        responsable.setTelefono(solicitud.telefono());
        responsable.setCorreo(correo);
        responsable.setActivo(true);

        return responsableRepository.save(responsable);
    }
}
