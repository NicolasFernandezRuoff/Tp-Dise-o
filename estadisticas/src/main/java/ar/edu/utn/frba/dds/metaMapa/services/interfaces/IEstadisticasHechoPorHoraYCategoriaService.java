package ar.edu.utn.frba.dds.metaMapa.services.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.CategoriaInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.estadisticas.IEstadisticaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosHoraCategorias;

import java.util.List;

public interface IEstadisticasHechoPorHoraYCategoriaService {
    List<IEstadisticaDTO> getEstadisticasPorHoraYCategoria(CategoriaInputDTO categoria);
}
