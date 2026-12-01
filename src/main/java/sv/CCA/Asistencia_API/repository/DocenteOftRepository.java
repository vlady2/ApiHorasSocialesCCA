package sv.CCA.Asistencia_API.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import sv.CCA.Asistencia_API.entity.DocenteOft;

@Repository
public interface DocenteOftRepository extends JpaRepository<DocenteOft, Long> {

    boolean existsByUsuario_IdAndOferta_Id(
        Long usuarioId,
        Long ofertaId
    );

    boolean existsByUsuario_IdAndOferta_IdAndIdNot(
        Long usuarioId,
        Long ofertaId,
        Long id
    );
}