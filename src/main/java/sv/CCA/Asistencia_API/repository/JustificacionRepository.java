package sv.CCA.Asistencia_API.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import sv.CCA.Asistencia_API.entity.Justificacion;

@Repository
public interface JustificacionRepository
    extends JpaRepository<Justificacion, Long> {

    boolean existsByAsistencia_IdAndEstado(
        Long asistenciaId,
        String estado
    );

    List<Justificacion> findAllByOrderByFechaSolicitudDesc();

    List<Justificacion>
        findByRegistradoPor_IdOrderByFechaSolicitudDesc(Long usuarioId);

}