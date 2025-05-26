package ar.edu.utn.frba.dds.metamapa.Models.repository;

import reactor.core.publisher.Mono;

public interface IProxyRepository {
    Mono<Void> guardarPath(Integer idFuente, String path);
    boolean existeUnPath (Integer idFuente);
    String pathdPor(Integer idFuente);
}
