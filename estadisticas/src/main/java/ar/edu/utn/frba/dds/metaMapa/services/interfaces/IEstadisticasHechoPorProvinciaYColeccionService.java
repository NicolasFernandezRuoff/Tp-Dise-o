package ar.edu.utn.frba.dds.metaMapa.services.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.ColeccionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.estadisticas.IEstadisticaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.hechos.EstadisticasHechosProvinciasColecciones;

import java.util.List;

public interface IEstadisticasHechoPorProvinciaYColeccionService {
    List<IEstadisticaDTO> getEstadisticasPorProvinciaPorColeccion(ColeccionInputDTO coleccion);
}
