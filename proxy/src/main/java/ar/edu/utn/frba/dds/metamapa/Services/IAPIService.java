package ar.edu.utn.frba.dds.metaMapa.services;

import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoOutputDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;


public interface IAPIService {
    Flux<HechoOutputDTO> buscarTodos(Integer idFuente, LocalDateTime updatedAt, Integer pagina, Integer pageSize);
    Mono<HechoOutputDTO> eliminarUnHecho(Integer idFuente,Integer idHecho);
    Mono<HechoOutputDTO> buscarHechoPor(Integer idFuente,Integer idHecho);
    Mono<Void> solicitarHechosAPI(Integer pagina, Integer pageSize);
    Mono<Void> actualizarHechos(Integer id,Integer pagina,Integer pageSize);
    Flux<HechoOutputDTO> todosLosHechos(LocalDateTime updatedAt);
}
