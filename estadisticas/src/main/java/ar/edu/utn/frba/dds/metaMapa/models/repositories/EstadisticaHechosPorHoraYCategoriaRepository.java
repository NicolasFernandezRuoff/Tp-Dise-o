package ar.edu.utn.frba.dds.metaMapa.models.repositories;

import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosHoraCategorias;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface EstadisticaHechosPorHoraYCategoriaRepository
        extends JpaRepository<EstadisticasHechosHoraCategorias, Long>,
            JpaSpecificationExecutor<EstadisticasHechosHoraCategorias> {
}
