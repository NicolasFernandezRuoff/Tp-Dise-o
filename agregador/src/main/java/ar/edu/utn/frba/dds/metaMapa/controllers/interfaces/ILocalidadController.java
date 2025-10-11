package ar.edu.utn.frba.dds.metaMapa.controllers.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.ubicacion.LocalidadOutputDTO;
import reactor.core.publisher.Flux;

public interface ILocalidadController {
    Flux<LocalidadOutputDTO> uploadLocalidades();
}
