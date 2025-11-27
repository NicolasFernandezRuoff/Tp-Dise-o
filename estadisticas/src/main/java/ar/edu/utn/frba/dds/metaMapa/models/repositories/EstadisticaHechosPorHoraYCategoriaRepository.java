package ar.edu.utn.frba.dds.metaMapa.models.repositories;

import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosHoraCategorias;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EstadisticaHechosPorHoraYCategoriaRepository
        extends JpaRepository<EstadisticasHechosHoraCategorias, Long>,
            JpaSpecificationExecutor<EstadisticasHechosHoraCategorias> {
    @Query("""
            SELECT e
            FROM EstadisticasHechosHoraCategorias e
            WHERE e.fechaElaboracion =
                  (SELECT MAX(e2.fechaElaboracion)
                   FROM EstadisticasHechosHoraCategorias  e2)
       """)
    List<EstadisticasHechosHoraCategorias> findAllLast();

    @Query("""
    SELECT e
    FROM EstadisticasHechosHoraCategorias e
    WHERE e.categoria.id = :categoriaId 
    AND e.fechaElaboracion = 
          (SELECT MAX(e2.fechaElaboracion)
           FROM EstadisticasHechosHoraCategorias e2
           WHERE e2.categoria.id = :categoriaId)
""")
    List<EstadisticasHechosHoraCategorias> findLastByCategoriaId(@Param("categoriaId") Long categoriaId);
}
