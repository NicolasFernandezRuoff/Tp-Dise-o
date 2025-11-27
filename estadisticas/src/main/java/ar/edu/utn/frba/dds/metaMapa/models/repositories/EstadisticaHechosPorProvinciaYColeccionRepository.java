package ar.edu.utn.frba.dds.metaMapa.models.repositories;

import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosProvinciasColecciones;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EstadisticaHechosPorProvinciaYColeccionRepository
        extends JpaRepository<EstadisticasHechosProvinciasColecciones, Long>,
        JpaSpecificationExecutor<EstadisticasHechosProvinciasColecciones> {
    @Query("""
            SELECT e
            FROM EstadisticasHechosProvinciasColecciones e
            WHERE e.fechaElaboracion =
                  (SELECT MAX(e2.fechaElaboracion)
                   FROM EstadisticasHechosProvinciasColecciones  e2)
       """)
    List<EstadisticasHechosProvinciasColecciones> findAllLast();

    @Query("""
    SELECT e
    FROM EstadisticasHechosProvinciasColecciones e
    WHERE e.coleccion.id = :coleccionId
    AND e.fechaElaboracion =
          (SELECT MAX(e2.fechaElaboracion)
           FROM EstadisticasHechosProvinciasColecciones e2
           WHERE e2.coleccion.id = :coleccionId)
""")
    List<EstadisticasHechosProvinciasColecciones> findLastByColeccionId(@Param("coleccionId") Long coleccionId);
}
