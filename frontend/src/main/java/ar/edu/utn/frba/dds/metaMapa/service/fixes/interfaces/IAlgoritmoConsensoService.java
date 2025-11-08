package ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.AlgoritmoConsensoDTO;
import reactor.core.publisher.Flux;

public interface IAlgoritmoConsensoService {
    Flux<AlgoritmoConsensoDTO> getAlgoritmosConsenso();
}
