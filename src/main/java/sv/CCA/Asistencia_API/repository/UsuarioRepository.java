package sv.CCA.Asistencia_API.repository;

import java.util.Optional;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sv.CCA.Asistencia_API.entity.Usuario;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    boolean existsByCorreo(String correo);
    boolean existsByDui(String dui);
    Optional<Usuario> findByCorreo(String correo);
    boolean existsByCorreoAndIdNot(String correo, Long id);
    boolean existsByDuiAndIdNot(String dui, Long id);
    List<Usuario> findByRol_NombreAndActivoTrue(String nombre);
}
