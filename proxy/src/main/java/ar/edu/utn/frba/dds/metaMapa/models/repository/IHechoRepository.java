package ar.edu.utn.frba.dds.metaMapa.models.repository;

import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoOutputDTO;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;

public interface IHechoRepository {

    boolean existeHechoCargado(Integer idFuente, Integer pageSize);
    Mono<List<HechoOutputDTO>> obtenerHechosDeUnaPagina(Integer idFuente, Integer pagina, Integer pageSize, LocalDateTime updatedAt);
    Mono<Void> guardarHechos(Integer idFuente, List<HechoOutputDTO> hechos);
    Mono<HechoOutputDTO> eliminarPor(Integer idFuente,Integer idHecho);
    Mono<HechoOutputDTO> obtenerHechoPor(Integer idFuente, Integer idHecho);
    public Mono<Void> actualizarHechos(Integer idFuente, List<HechoOutputDTO> hechosActuales);
}
