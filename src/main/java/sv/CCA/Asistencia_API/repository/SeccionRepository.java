package sv.CCA.Asistencia_API.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import sv.CCA.Asistencia_API.entity.Seccion;

@Repository
public interface SeccionRepository extends JpaRepository<Seccion, Long> {
    boolean existsByGrado(String Grado);
}