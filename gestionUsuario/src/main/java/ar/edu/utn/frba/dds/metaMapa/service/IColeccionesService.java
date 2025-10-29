package ar.edu.utn.frba.dds.metaMapa.service;

import ar.edu.utn.frba.dds.metaMapa.models.dto.ColeccionAgregacion;
import ar.edu.utn.frba.dds.metaMapa.models.dto.ColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.FiltrosAgregadorDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.FiltrosDTO;
import org.springframework.web.bind.annotation.RequestParam;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IColeccionesService {
    Flux<ColeccionDTO> obtenerColecciones();
    Mono<ColeccionDTO> obtenerColeccionPorIdConFiltro(Long idColeccion, FiltrosAgregadorDTO filtro);
    Mono<ColeccionDTO> obtenerColeccionPorId(Long idColeccion);
    Mono<ColeccionAgregacion> crearColeccion(ColeccionDTO nuevaColeccion);
    Mono<ColeccionDTO> actualizarColeccion(Long id, ColeccionDTO coleccion);
    Mono<Void> eliminarColeccion(Long id);
}
