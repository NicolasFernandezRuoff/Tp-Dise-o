package ar.edu.utn.frba.dds.metaMapa.models.repositories;

import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosCategorias;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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
            ORDER BY e.cantidadHechos DESC
       """)
        List<EstadisticasHechosCategorias> findTop10Last(Pageable pageable);

        @Query("""
    SELECT e
    FROM EstadisticasHechosCategorias e
    WHERE e.categoria.id = :categoriaId 
    AND e.fechaElaboracion = 
          (SELECT MAX(e2.fechaElaboracion)
           FROM EstadisticasHechosCategorias e2
           WHERE e2.categoria.id = :categoriaId)
""")
        List<EstadisticasHechosCategorias> findLastByCategoriaId(@Param("categoriaId") Long categoriaId);

        @Query("""
            SELECT e
            FROM EstadisticasHechosCategorias e
            WHERE e.fechaElaboracion =
                  (SELECT MAX(e2.fechaElaboracion)
                   FROM EstadisticasHechosCategorias  e2)
            ORDER BY e.cantidadHechos DESC
       """)
        List<EstadisticasHechosCategorias> findAllLast();
}
