package ar.edu.utn.frba.dds.metaMapa.controllers.interfaces.ubicacion;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.ubicacion.LocalidadOutputDTO;
import reactor.core.publisher.Flux;

import java.util.List;

public interface ILocalidadController {
    Flux<LocalidadOutputDTO> uploadLocalidades();
    Flux<LocalidadOutputDTO> findAllLocalidades();
}
