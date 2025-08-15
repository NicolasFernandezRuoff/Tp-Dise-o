package ar.edu.utn.frba.dds.metaMapa.models.repository;

import reactor.core.publisher.Mono;

import java.util.List;

public interface IProxyRepository {
    Mono<Void> guardarPath(Long idFuente, String path);
    boolean existeUnPath (Long idFuente);
    String pathdPor(Long idFuente);
    List<Long> obtenerIdFuentes();
}
