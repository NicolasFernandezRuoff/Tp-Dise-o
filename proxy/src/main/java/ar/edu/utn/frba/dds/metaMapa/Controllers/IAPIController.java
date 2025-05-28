package ar.edu.utn.frba.dds.metaMapa.controllers;

import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

public interface IAPIController {

    Flux<HechoDTO> obtenerHechos(String updatedAt);
    Flux<HechoDTO> obtenerHechosAPI(Long id, String updatedAt, Integer pagina, Integer pageSize);
    Mono<HechoDTO> marcarHechoComoEliminar(Long idFuente, Long idHecho);
    Mono<HechoDTO> obtenerHechoPorId(Long idFuente, Long idHecho);
    String test();
}
