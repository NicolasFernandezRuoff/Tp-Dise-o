package ar.edu.utn.frba.dds.metaMapa.models.repositories;

import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosProvinciaCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosProvinciasColecciones;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EstadisticaHechosPorProvinciaYCategoriaRepository
        extends JpaRepository<EstadisticasHechosProvinciaCategorias, Long>,
                JpaSpecificationExecutor<EstadisticasHechosProvinciaCategorias> {
    @Query("""
            SELECT e
            FROM EstadisticasHechosProvinciaCategorias e
            WHERE e.fechaElaboracion =
                  (SELECT MAX(e2.fechaElaboracion)
                   FROM EstadisticasHechosProvinciaCategorias  e2)
            ORDER BY e.cantidadHechos DESC
       """)
    List<EstadisticasHechosProvinciaCategorias> findTop10Last(Pageable pageable);


    @Query("""
    SELECT e
    FROM EstadisticasHechosProvinciaCategorias e
    WHERE e.categoria.id = :categoriaId 
    AND e.fechaElaboracion = 
          (SELECT MAX(e2.fechaElaboracion)
           FROM EstadisticasHechosProvinciaCategorias e2
           WHERE e2.categoria.id = :categoriaId)
""")
    List<EstadisticasHechosProvinciaCategorias> findLastByCategoriaId(@Param("categoriaId") Long categoriaId);


    @Query("""
            SELECT e
            FROM EstadisticasHechosProvinciaCategorias e
            WHERE e.fechaElaboracion =
                  (SELECT MAX(e2.fechaElaboracion)
                   FROM EstadisticasHechosProvinciaCategorias  e2)
            ORDER BY e.cantidadHechos DESC
       """)
    List<EstadisticasHechosProvinciaCategorias> findAllLast();
}
