package ar.edu.utn.frba.dds.metaMapa.service.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.keys.HechoKey;
import reactor.core.publisher.Mono;

public interface IDinamicaClient {
    Mono<Void> sendDeletedHecho(HechoKey hechoKey);
}
