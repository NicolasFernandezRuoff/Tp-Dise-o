package ar.edu.utn.frba.dds.metaMapa.models.repositories;

import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosCategorias;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface EstadisticaHechosPorCategoriaRepository extends
                                                JpaRepository<EstadisticasHechosCategorias, Long>,
                                                JpaSpecificationExecutor<EstadisticasHechosCategorias>
        {

}
