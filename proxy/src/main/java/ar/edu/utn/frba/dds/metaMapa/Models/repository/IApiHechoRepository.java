package ar.edu.utn.frba.dds.metaMapa.models.repository;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;

public interface IApiHechoRepository {

    boolean existeHechoCargado(Long idFuente, Integer pageSize);
    Flux<Hecho> obtenerHechosDeUnaPagina(Long idFuente, Integer pagina, Integer pageSize, LocalDateTime updatedAt);
    Mono<Void> guardarHechos(Long idFuente, List<Hecho> hechos);
    Mono<Hecho> eliminarPor(Long idFuente,Long idHecho);
    Mono<Hecho> obtenerHechoPor(Long idFuente, Long idHecho);
    Mono<Void> actualizarHechos(Long idFuente, List<Hecho> hechosActuales);
    Flux<Hecho> obtenerHechos(LocalDateTime updatedAt);
}
