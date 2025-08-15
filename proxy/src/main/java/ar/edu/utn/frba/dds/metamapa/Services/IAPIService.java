package ar.edu.utn.frba.dds.metaMapa.services;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;


public interface IAPIService {
    Flux<HechoDTO> obtenerHechos(LocalDateTime updatedAt);
    Flux<HechoDTO> obtenerHechosAPI(Long idFuente, LocalDateTime updatedAt, Integer pagina, Integer pageSize);
    Mono<HechoDTO> marcarHechoComoEliminar(Long idFuente,Long idHecho);
    Mono<HechoDTO> obtenerHechoPorId(Long idFuente,Long idHecho);
    Mono<Void> actualizarHechos(Long id,Integer pagina,Integer pageSize);
    Mono<Void> pushBaseFuente();
}
