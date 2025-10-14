package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.hechos.consensuados;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoConsensuado;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Modifying;

import reactor.core.publisher.Mono;

import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JpaHechoConsensuadoRepository extends JpaRepository<HechoConsensuado, Long> {
    /**
     * Convencion de JPA para buscar por la FK en la columna Coleccion
     * @param idColeccion
     * @return List<HechoConsensuado>
     */
    List<HechoConsensuado> findAllByColeccion_Id(Long idColeccion);

    @Modifying
    @Query("DELETE FROM HechoConsensuado h WHERE h.coleccion.id = :idColeccion")
    @Transactional
    void deleteAllByColeccion_Id(@Param("idColeccion") Long idColeccion);

    @Query("""
        SELECT h.hecho.id
        FROM HechoConsensuado h
        WHERE h.coleccion.id = :idColeccion
""")
    List<Long> findAllIdsByColeccion_Id(Long idColeccion);
}
