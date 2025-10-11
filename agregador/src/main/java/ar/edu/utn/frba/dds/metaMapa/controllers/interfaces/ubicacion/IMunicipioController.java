package ar.edu.utn.frba.dds.metaMapa.controllers.interfaces.ubicacion;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.ubicacion.MunicipioOutputDTO;
import reactor.core.publisher.Flux;

import java.util.List;

public interface IMunicipioController {
    Flux<MunicipioOutputDTO> uploadMunicipios();
    Flux<MunicipioOutputDTO> findAllMunicipios();
}
