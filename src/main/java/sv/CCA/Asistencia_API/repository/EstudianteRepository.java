package sv.CCA.Asistencia_API.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import sv.CCA.Asistencia_API.entity.Estudiante;

public interface EstudianteRepository extends JpaRepository<Estudiante, Long> {

    boolean existsByNieIgnoreCase(String nie);

    boolean existsByNieIgnoreCaseAndIdNot(String nie, Long id);

    List<Estudiante> findAllByOrderByApellidosAscNombresAsc();
}