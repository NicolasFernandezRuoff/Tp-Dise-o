package ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.AlgoritmoConsensoDTO;
import reactor.core.publisher.Flux;

import java.util.List;

public interface IAlgoritmoConsensoService {
    List<AlgoritmoConsensoDTO> getAlgoritmosConsenso();
}
