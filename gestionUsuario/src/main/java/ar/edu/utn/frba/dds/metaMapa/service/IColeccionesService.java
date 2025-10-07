package ar.edu.utn.frba.dds.metaMapa.service;

import ar.edu.utn.frba.dds.metaMapa.models.dto.ColeccionDTO;
import reactor.core.publisher.Flux;

import java.util.List;

public interface IColeccionesService {
    Flux<ColeccionDTO> obtenerColecciones();
}
