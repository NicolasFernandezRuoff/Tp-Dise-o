package ar.edu.utn.frba.dds.metaMapa.models.repositories;

import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosProvinciasColecciones;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EstadisticaHechosPorProvinciaYColeccionRepository
        extends JpaRepository<Long, EstadisticasHechosProvinciasColecciones> {
}
