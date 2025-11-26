package ar.edu.utn.frba.dds.metaMapa.service.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.CategoriaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionSOLOPARAVIEWDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.estadisticas.EstadisticaHechosCategoriaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.estadisticas.EstadisticaHechosHoraCategoriaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.estadisticas.EstadisticaHechosProvinciaCategoriaDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.estadisticas.EstadisticaHechosProvinciaColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.estadisticas.EstadisticasSolicitudesSpamDTO;

import java.util.List;

public interface IEstadisticaService {
    List<CategoriaDTO> obtenerCategorias();
    List<ColeccionSOLOPARAVIEWDTO> obtenerColecciones();
    List<EstadisticaHechosCategoriaDTO> getEstadisticasHechosCategoriasToFront(Long categoriaId);
    List<EstadisticaHechosHoraCategoriaDTO> getEstadisticasHoraCategoriasToFront(Long categoriaId);
    List<EstadisticaHechosProvinciaCategoriaDTO> getEstadisticasProvinciaCategoriasToFront(Long categoriaId);
    List<EstadisticaHechosProvinciaColeccionDTO> getEstadisticasProvinciaColeccionesToFront(Long coleccionId);
    List<EstadisticasSolicitudesSpamDTO> getEstadisticasSpam();
}

