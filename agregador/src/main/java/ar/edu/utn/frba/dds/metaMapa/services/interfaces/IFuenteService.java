package ar.edu.utn.frba.dds.metaMapa.services.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.FuenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteHashCode;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoHashCode;
import reactor.core.publisher.Mono;

public interface IFuenteService {
    Mono<Fuente> findByFuenteHashCode(FuenteHashCode f);
    Mono<Void> sendDeletedHechoToDinamica(FuenteHashCode f);
    Mono<Fuente> saveFuente(FuenteDTO f);
    Mono<Fuente> deleteFuente(FuenteDTO f);
}
