package sv.CCA.Asistencia_API.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import sv.CCA.Asistencia_API.entity.AsignacionSec;

@Repository
public interface AsignacionSecRepository
        extends JpaRepository<AsignacionSec, Long> {

    boolean existsByUsuario_IdAndSeccion_IdAndPeriodo_Id(
        Long usuarioId,
        Long seccionId,
        Long periodoId
    );

    boolean existsByUsuario_IdAndSeccion_IdAndPeriodo_IdAndIdNot(
        Long usuarioId,
        Long seccionId,
        Long periodoId,
        Long id
    );
}