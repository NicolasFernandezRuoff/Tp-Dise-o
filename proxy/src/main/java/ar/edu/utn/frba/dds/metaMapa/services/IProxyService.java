package ar.edu.utn.frba.dds.metaMapa.services;

import ar.edu.utn.frba.dds.metaMapa.dtos.ColeccionesOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.Filtros.HechoFiltroDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeEliminacionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.fuente.FuenteDTOInput;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


public interface IProxyService {
    Flux<HechoDTO> obtenerHechos(Long id, HechoFiltroDTO filtros);
    Mono<Void> actualizarHechos(HechoFiltroDTO filtro);
    Mono<Void> agregarFuente(FuenteDTOInput fuenteDTOInput);
    Mono<HechoDTO> obtenerHechoPorId(Long idFuente, Long idHecho);
    Flux<ColeccionesOutputDTO> obtenerColeccionesPorIdMetaMapa(Long idFuente);
    Flux<HechoDTO> obtenerHechosPorIdMetaMapaYIdColeccion(Long idFuente, Long idColecion);
    Mono<Void> generarSolicitudDeEliminacion(Long idFuente, SolicitudDeEliminacionDTO solicitudEliminacionDTO);

}
