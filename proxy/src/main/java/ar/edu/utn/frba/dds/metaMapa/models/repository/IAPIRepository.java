package ar.edu.utn.frba.dds.metaMapa.models.repository;

import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoOutputDTO;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IAPIRepository {

    boolean existePaginaDeFuente(Integer idFuente, Integer pagina, Integer pageSize);
    Mono<List<HechoOutputDTO>> obtenerHechosDeUnaPagina(Integer idFuente, Integer pagina, Integer pageSize);
    Mono<Void> guardarHechos(Integer idFuente, Integer pagina, List<HechoOutputDTO> hechos);
    Mono<HechoOutputDTO> eliminarPor(Integer idFuente,Integer idHecho);
}
