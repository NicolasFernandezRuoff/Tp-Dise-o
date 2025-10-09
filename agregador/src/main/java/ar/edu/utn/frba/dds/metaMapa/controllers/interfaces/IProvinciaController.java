package ar.edu.utn.frba.dds.metaMapa.controllers.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.ProvinciaOutputDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface IProvinciaController {
    Flux<ProvinciaOutputDTO> uploadProvincias();
}
