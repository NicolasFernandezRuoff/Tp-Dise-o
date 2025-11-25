package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.hechos.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.Optional;

@Repository
public interface JpaHechoRepository extends JpaRepository<Hecho, Long>, JpaSpecificationExecutor<Hecho> {

    /**
     * Fuente_Id es convencion de JPA, lo que hace es ir a la columna Fuente de Hecho y buscar la FK
     * @param id de la fuente INTERNA de agregacion
     * @return List<Hecho>
     */
    List<Hecho> findByFuente_Id(Long id);

    @Modifying
    @Query("""
        UPDATE Hecho h
        SET h.eliminado = true 
        WHERE h.id = :id
""")
    @Transactional
    void setEliminadoTrue(@PathVariable Long id);

    Optional<Hecho> findByFuenteAndIdPorFuente(Fuente fuente, Long idPorFuente);

}
