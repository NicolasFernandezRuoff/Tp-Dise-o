package ar.edu.utn.frba.dds.metaMapa.controllers.interfaces.ubicacion;


import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.ubicacion.PaisOutputDTO;
import reactor.core.publisher.Mono;

public interface IPaisController {
    Mono<PaisOutputDTO> uploadPais();
    Mono<PaisOutputDTO> findPais(Long id);
}
