package ar.edu.utn.frba.dds.metaMapa.models.repositories;

import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosProvinciaCategorias;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EstadisticaHechosPorProvinciaYCategoriaRepository
        extends JpaRepository<Long, EstadisticasHechosProvinciaCategorias> {
}
