package sv.CCA.Asistencia_API.controller;

import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sv.CCA.Asistencia_API.entity.Rol;
import sv.CCA.Asistencia_API.repository.RolRepository;

@RestController
@RequestMapping("/api/roles")
@PreAuthorize("hasAnyRole('DIRECTOR', 'SUBDIRECTOR')")
public class RolController {

    private final RolRepository rolRepository;

    public RolController(RolRepository rolRepository) {
        this.rolRepository = rolRepository;
    }

    @GetMapping
    public List<Rol> listar() {
        return rolRepository.findAll();
    }
}
