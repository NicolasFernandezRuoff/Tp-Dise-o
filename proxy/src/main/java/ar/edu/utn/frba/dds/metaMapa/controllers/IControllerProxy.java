package ar.edu.utn.frba.dds.metaMapa.controllers;

import ar.edu.utn.frba.dds.metaMapa.models.Filtros.HechoFiltroDTO;
import ar.edu.utn.frba.dds.metaMapa.models.fuente.FuenteDTOInput;
import ar.edu.utn.frba.dds.metaMapa.models.mapper.dto.ColeccionOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.mapper.dto.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.mapper.dto.SolicitudDeEliminacionDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface IControllerProxy {
    Flux<HechoDTO> obtenerHechosAPI(Long id, HechoFiltroDTO filtros);
    Mono<Long> agregarFuente(FuenteDTOInput fuenteDTOInput);
    Mono<HechoDTO> obtenerHechoPorId(Long idFuente, Long idHecho);
    String test();
    Flux<ColeccionOutputDTO> obtenerColeccionesPorIdMetaMapa(Long id);
    Flux<HechoDTO> obtenerHechosPorIdMetaMapaYIdColeccion(Long idFuente, Long idColeccion);
    Mono<Void> generarSolicitudDeEliminacion(Long idFuente, SolicitudDeEliminacionDTO solicitudEliminacionDTO);
}
