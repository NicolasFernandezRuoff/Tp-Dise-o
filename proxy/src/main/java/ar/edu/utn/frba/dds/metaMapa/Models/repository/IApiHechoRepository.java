package ar.edu.utn.frba.dds.metaMapa.models.repository;

import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;

public interface IApiHechoRepository {

    boolean existeHechoCargado(Long idFuente, Integer pageSize);
    Flux<HechoDTO> obtenerHechosDeUnaPagina(Long idFuente, Integer pagina, Integer pageSize, LocalDateTime updatedAt);
    Mono<Void> guardarHechos(Long idFuente, List<HechoDTO> hechos);
    Mono<HechoDTO> eliminarPor(Long idFuente,Long idHecho);
    Mono<HechoDTO> obtenerHechoPor(Long idFuente, Long idHecho);
    Mono<Void> actualizarHechos(Long idFuente, List<HechoDTO> hechosActuales);
    Flux<HechoDTO> getTodosLosHechos(LocalDateTime updatedAt);
}
