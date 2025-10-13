package ar.edu.utn.frba.dds.metaMapa.service;

import ar.edu.utn.frba.dds.metaMapa.models.dto.AlgoritmoConsensoInputDTO;
import reactor.core.publisher.Flux;

public interface IAlgoritmoDeConsensoService {
    Flux<AlgoritmoConsensoInputDTO> obtenerAlgorimoDeConsenso();
}
