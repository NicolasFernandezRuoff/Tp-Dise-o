package ar.edu.utn.frba.dds.metaMapa.models.repositories;

import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosHoraCategorias;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EstadisticaHechosPorHoraYCategoriaRepository
        extends JpaRepository<Long, EstadisticasHechosHoraCategorias> {
}
