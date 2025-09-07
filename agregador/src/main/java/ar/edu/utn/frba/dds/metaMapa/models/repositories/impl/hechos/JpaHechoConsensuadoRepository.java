package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoConsensuado;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Profile("jpa")
public interface JpaHechoConsensuadoRepository extends JpaRepository<HechoConsensuado, Long> {
    /**
     * Convencion de JPA para buscar por la FK en la columna Coleccion
     * @param idColeccion
     * @return List<HechoConsensuado>
     */
    List<HechoConsensuado> findAllByColeccion_Id(Long idColeccion);
}
