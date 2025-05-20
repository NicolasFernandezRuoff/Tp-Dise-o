package ar.edu.utn.frba.dds.metaMapa.services;

import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoOutputDTO;
import reactor.core.publisher.Mono;

import java.util.List;


public interface IAPIService {
    Mono<List<HechoOutputDTO>> buscarTodos(Integer pagina, Integer pageSize);
}