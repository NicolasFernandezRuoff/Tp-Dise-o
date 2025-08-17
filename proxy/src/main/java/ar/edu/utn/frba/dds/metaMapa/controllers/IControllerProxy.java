package ar.edu.utn.frba.dds.metaMapa.controllers;

import ar.edu.utn.frba.dds.metaMapa.dtos.ColeccionesOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.Filtros.HechoFiltroDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeEliminacionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.fuente.FuenteDTOInput;
import org.springframework.web.bind.annotation.RequestBody;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface IControllerProxy {
    Flux<HechoDTO> obtenerHechosAPI(Long id, HechoFiltroDTO filtros);
    Mono<Void> agregarFuente(FuenteDTOInput fuenteDTOInput);
    Mono<HechoDTO> obtenerHechoPorId(Long idFuente, Long idHecho);
    String test();
    Flux<ColeccionesOutputDTO> obtenerColeccionesPorIdMetaMapa(Long id);
    Flux<HechoDTO> obtenerHechosPorIdMetaMapaYIdColeccion(Long idFuente, Long idColeccion);
    Mono<Void> generarSolicitudDeEliminacion(Long idFuente, SolicitudDeEliminacionDTO solicitudEliminacionDTO);
}
