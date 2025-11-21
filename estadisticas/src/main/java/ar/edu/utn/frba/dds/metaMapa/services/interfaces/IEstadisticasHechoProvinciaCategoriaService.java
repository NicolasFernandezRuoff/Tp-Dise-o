package ar.edu.utn.frba.dds.metaMapa.services.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.CategoriaInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.estadisticas.IEstadisticaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosProvinciaCategorias;

import java.util.List;

public interface IEstadisticasHechoProvinciaCategoriaService {
    List<IEstadisticaDTO> getEstadisticasProvinciaYCategoria(List<CategoriaInputDTO> categorias);
}
