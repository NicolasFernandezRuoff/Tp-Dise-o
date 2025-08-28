package ar.edu.utn.frba.dds.metaMapa.models.adapters.apis;

import ar.edu.utn.frba.dds.metaMapa.models.Filtros.HechoFiltroDTO;

import ar.edu.utn.frba.dds.metaMapa.models.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.mapper.dto.ColeccionOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.mapper.dto.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.mapper.dto.SolicitudDeEliminacionDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface Adapter {
    Flux<Hecho> obteneHecho (HechoFiltroDTO filtros);
    Flux<ColeccionOutputDTO> obtenerColecciones();
    Flux<HechoDTO> obtenerColeccionesPorId(Long idColeccion);
    Mono<Void> generarSolicitud(SolicitudDeEliminacionDTO solicitudEliminacionDTO);
}
