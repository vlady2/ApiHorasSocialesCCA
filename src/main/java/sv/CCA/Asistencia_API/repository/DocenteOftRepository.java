package sv.CCA.Asistencia_API.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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

    @Query("""
        SELECT COUNT(d) > 0
        FROM DocenteOft d
        WHERE d.usuario.id = :usuarioId
        AND d.oferta.id = :ofertaId
        AND d.activo = true
    """)
    boolean tieneOfertaActiva(
        @Param("usuarioId") Long usuarioId,
        @Param("ofertaId") Long ofertaId
    );
}