package ar.edu.utn.frba.dds.metamapa.Services;

import ar.edu.utn.frba.dds.metamapa.Models.dtos.HechoOutputDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;


public interface IAPIService {
    Flux<HechoOutputDTO> buscarTodos(Integer idFuente, LocalDateTime updatedAt, Integer pagina, Integer pageSize);
    Mono<HechoOutputDTO> eliminarUnHecho(Integer idFuente,Integer idHecho);
    Mono<HechoOutputDTO> buscarHechoPor(Integer idFuente,Integer idHecho);
    Mono<Void> solicitarHechosAPI(Integer pagina, Integer pageSize);
    Mono<Void> actualizarHechos(Integer id,Integer pagina,Integer pageSize);
}
