package ar.edu.utn.frba.dds.metaMapa.controllers.interfaces.ubicacion;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.ubicacion.ProvinciaOutputDTO;
import reactor.core.publisher.Flux;

public interface IProvinciaController {
    Flux<ProvinciaOutputDTO> uploadProvincias();
    Flux<ProvinciaOutputDTO> findAllProvincias();
}
