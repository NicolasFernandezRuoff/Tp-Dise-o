package ar.edu.utn.frba.dds.metaMapa.models.adapters.pushBase;

import reactor.core.publisher.Mono;

public interface IPushBaseAdapter {
    Mono<Void> notificarPushBase(Long idFuente, String urlFuente);
}
