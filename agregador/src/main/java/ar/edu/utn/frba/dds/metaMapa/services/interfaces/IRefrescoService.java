package ar.edu.utn.frba.dds.metaMapa.services.interfaces;

import reactor.core.publisher.Mono;

public interface IRefrescoService {

    /**
     * Refresca todos los hechos del sistema.
     *
     * @return Mono<Void> que se completa cuando la operación finaliza.
     */
    Mono<Void> refreshAllHechos();
}

