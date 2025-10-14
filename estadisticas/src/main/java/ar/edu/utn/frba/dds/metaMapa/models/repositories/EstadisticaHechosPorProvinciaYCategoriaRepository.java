package ar.edu.utn.frba.dds.metaMapa.models.repositories;

import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosProvinciaCategorias;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosProvinciasColecciones;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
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
       """)
    List<EstadisticasHechosProvinciaCategorias> findAllLast();
}
