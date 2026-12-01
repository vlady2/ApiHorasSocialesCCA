package sv.CCA.Asistencia_API.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import sv.CCA.Asistencia_API.entity.OfertaAsg;

@Repository
public interface OfertaAsgRepository extends JpaRepository<OfertaAsg, Long> {

    boolean existsByAsignatura_IdAndSeccion_IdAndPeriodo_Id(
        Long asignaturaId,
        Long seccionId,
        Long periodoId
    );

    boolean existsByAsignatura_IdAndSeccion_IdAndPeriodo_IdAndIdNot(
        Long asignaturaId,
        Long seccionId,
        Long periodoId,
        Long id
    );
}