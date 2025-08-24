package ar.edu.utn.frba.dds.metaMapa.services.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.FuenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteHashCode;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoHashCode;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IFuenteService {
    Mono<FuenteDTO> findByFuenteHashCode(FuenteHashCode f);
    Mono<Void> sendDeletedHechoToDinamica(FuenteHashCode f);
    Mono<FuenteDTO> saveFuente(FuenteDTO f);
    Mono<Void> deleteFuente(FuenteDTO f);
    Mono<List<FuenteDTO>> findAllFuentes();
}
