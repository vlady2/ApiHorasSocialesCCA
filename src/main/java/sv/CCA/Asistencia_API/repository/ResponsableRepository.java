package sv.CCA.Asistencia_API.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sv.CCA.Asistencia_API.entity.Responsable;

@Repository
public interface ResponsableRepository extends JpaRepository<Responsable, Long> {
    boolean existsByCorreo(String correo);
}
