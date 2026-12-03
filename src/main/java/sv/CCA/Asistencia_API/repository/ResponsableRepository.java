package sv.CCA.Asistencia_API.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import sv.CCA.Asistencia_API.entity.Responsable;

public interface ResponsableRepository extends JpaRepository<Responsable, Long> {

    boolean existsByCorreoIgnoreCase(String correo);

    boolean existsByCorreoIgnoreCaseAndIdNot(String correo, Long id);

    List<Responsable> findAllByOrderByApellidosAscNombresAsc();
}