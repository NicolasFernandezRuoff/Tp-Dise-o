package ar.edu.utn.frba.dds.metaMapa.models.adapters.apis;

import ar.edu.utn.frba.dds.metaMapa.dtos.ColeccionesOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.Filtros.HechoFiltroDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeEliminacionDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface Adapter {
    Flux<Hecho> obteneHecho (HechoFiltroDTO filtros);
    Flux<ColeccionesOutputDTO> obtenerColecciones();
    Flux<HechoDTO> obtenerColeccionesPorId(Long idColeccion);
    Mono<Void> generarSolicitud(SolicitudDeEliminacionDTO solicitudEliminacionDTO);
}
