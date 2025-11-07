package ar.edu.utn.frba.dds.metaMapa.service.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionAgregacion;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.FiltrosAgregadorDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface IColeccionesService {
    Flux<ColeccionDTO> obtenerColecciones();
    Mono<ColeccionDTO> obtenerColeccionPorIdConFiltro(Long idColeccion, FiltrosAgregadorDTO filtro);

    Mono<ColeccionAgregacion> crearColeccion(ColeccionDTO nuevaColeccion);
}
