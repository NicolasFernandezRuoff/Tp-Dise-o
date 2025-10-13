package ar.edu.utn.frba.dds.metaMapa.services;

import ar.edu.utn.frba.dds.metaMapa.models.Filtros.HechoFiltroDTO;
import ar.edu.utn.frba.dds.metaMapa.models.Fuente.FuenteDTOInput;
import ar.edu.utn.frba.dds.metaMapa.models.mapper.dto.ColeccionOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.mapper.dto.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.mapper.dto.SolicitudDeEliminacionDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


public interface IProxyService {
    Flux<HechoDTO> obtenerHechos(Long id, HechoFiltroDTO filtros);
    Mono<Void> actualizarHechos(HechoFiltroDTO filtro);
    Mono<Long> agregarFuente(FuenteDTOInput fuenteDTOInput);
    Mono<HechoDTO> obtenerHechoPorId(Long idFuente, Long idHecho);
    Flux<ColeccionOutputDTO> obtenerColeccionesPorIdMetaMapa(Long idFuente);
    Flux<HechoDTO> obtenerHechosPorIdMetaMapaYIdColeccion(Long idFuente, Long idColecion);
    Mono<Void> generarSolicitudDeEliminacion(Long idFuente, SolicitudDeEliminacionDTO solicitudEliminacionDTO);

}
