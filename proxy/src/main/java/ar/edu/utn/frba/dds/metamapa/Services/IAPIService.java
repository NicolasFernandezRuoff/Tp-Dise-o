package ar.edu.utn.frba.dds.metaMapa.services;

import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;


public interface IAPIService {
    Flux<HechoDTO> buscarTodos(Long idFuente, LocalDateTime updatedAt, Integer pagina, Integer pageSize);
    Mono<HechoDTO> eliminarUnHecho(Long idFuente,Long idHecho);
    Mono<HechoDTO> buscarHechoPor(Long idFuente,Long idHecho);
    Mono<Void> solicitarHechosAPI(Integer pagina, Integer pageSize);
    Mono<Void> actualizarHechos(Long id,Integer pagina,Integer pageSize);
    Flux<HechoDTO> todosLosHechos(LocalDateTime updatedAt);
}
