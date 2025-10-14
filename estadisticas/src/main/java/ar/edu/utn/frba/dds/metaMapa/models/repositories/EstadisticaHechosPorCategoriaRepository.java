package ar.edu.utn.frba.dds.metaMapa.models.repositories;

import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosCategorias;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EstadisticaHechosPorCategoriaRepository extends
                                                JpaRepository<EstadisticasHechosCategorias, Long>,
                                                JpaSpecificationExecutor<EstadisticasHechosCategorias> {
        @Query("""
            SELECT e
            FROM EstadisticasHechosCategorias e
            WHERE e.fechaElaboracion =
                  (SELECT MAX(e2.fechaElaboracion)
                   FROM EstadisticasHechosCategorias  e2)
       """)
        List<EstadisticasHechosCategorias> findAllLast();
}
