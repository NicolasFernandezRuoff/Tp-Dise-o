package ar.edu.utn.frba.dds.metaMapa.models.mapper;

import ar.edu.utn.frba.dds.metaMapa.models.Filtros.HechoFiltroDTO;
import ar.edu.utn.frba.dds.metaMapa.models.hechos.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.models.hechos.Ubicacion;
import ar.edu.utn.frba.dds.metaMapa.models.mapper.dto.DataHechoAPI;
import ar.edu.utn.frba.dds.metaMapa.models.mapper.dto.FuenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.mapper.dto.HechoDTO;

import java.util.concurrent.atomic.AtomicInteger;


public class MapperProxy {
    private static final AtomicInteger count = new AtomicInteger(0);

    public static Hecho hechoAPItoHecho(DataHechoAPI apiResponse, Long idFuente){
        Categoria categoria = new Categoria(apiResponse.getCategoria());
        Ubicacion ubicacion = new Ubicacion(apiResponse.getLatitud(), apiResponse.getLongitud());
        return Hecho.builder()
                .idFuente(idFuente)
                .id((long) count.incrementAndGet())
                .titulo(apiResponse.getTitulo())
                .descripcion(apiResponse.getDescripcion())
                .categoria(categoria)
                .ubicacion(ubicacion)
                .etiquetas(null)
                .fechaAcontecimiento(apiResponse.getFecha_hecho())
                .fechaAlta(apiResponse.getCreated_at())
                .origen(OrigenHecho.PROXY)
                .multimedia(null)
                .updateAt(apiResponse.getUpdated_at())
                .eliminado(false)
                .consensuado(true)
                .build();
    }

    public static HechoDTO hechoToHechoDTO(Hecho hecho, Long id) {
        return HechoDTO.builder()
                .titulo(hecho.getTitulo())
                .descripcion(hecho.getDescripcion())
                .categoria(hecho.getCategoria())
                .ubicacion(hecho.getUbicacion())
                .fechaAcontecimiento(hecho.getFechaAcontecimiento())
                .fechaAlta(hecho.getFechaAlta())
                .origen(OrigenHecho.PROXY)
                .idFuente(id)
                .idHecho((long) count.incrementAndGet())
                .etiquetas(hecho.getEtiquetas())
                .eliminado(hecho.isEliminado())
                .multimedia(hecho.getMultimedia())
                .idContribuyente(hecho.getIdContribuyente())
                .updateAt(hecho.getUpdateAt())
                .build();
    }

    public static HechoFiltroDTO actualizarFiltro(HechoFiltroDTO filtro) {
        HechoFiltroDTO nuevo = new HechoFiltroDTO();
        nuevo.setId(filtro.getId());
        nuevo.setLastUpdate(filtro.getLastUpdate());
        nuevo.setPagina(filtro.getPagina() + 1);
        nuevo.setPageSize(filtro.getPageSize());
        nuevo.setCategoria(filtro.getCategoria());
        nuevo.setFechaReporteDesde(filtro.getFechaReporteDesde());
        nuevo.setFechaReporteHasta(filtro.getFechaReporteHasta());
        nuevo.setFechaAcontecimientoDesde(filtro.getFechaAcontecimientoDesde());
        nuevo.setFechaAcontecimientoHasta(filtro.getFechaAcontecimientoHasta());
        nuevo.setUbicacion(filtro.getUbicacion());
        return nuevo;
    }

    public static FuenteDTO fuenteToFuenteDTO(Long idFuente, String path, OrigenHecho origenFuente) {
        return FuenteDTO.builder()
                .id(idFuente)
                .path(path)
                .tipoFuente(origenFuente)
                .build();
    }
}
