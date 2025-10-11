package ar.edu.utn.frba.dds.metaMapa.controllers.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.ubicacion.MunicipioOutputDTO;
import reactor.core.publisher.Flux;

public interface IMunicipioController {
    Flux<MunicipioOutputDTO> uploadMunicipios();
}
