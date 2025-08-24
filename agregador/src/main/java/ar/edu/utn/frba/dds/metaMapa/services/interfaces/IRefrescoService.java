package ar.edu.utn.frba.dds.metaMapa.services.interfaces;

import reactor.core.publisher.Mono;

public interface IRefrescoService {
    Mono<Void> refreshAllHechos();
}
