package ar.edu.utn.frba.dds.metaMapa.models.repositories;

import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosCategorias;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EstadisticaHechosPorCategoriaRepository extends JpaRepository<Long, EstadisticasHechosCategorias> {
}
