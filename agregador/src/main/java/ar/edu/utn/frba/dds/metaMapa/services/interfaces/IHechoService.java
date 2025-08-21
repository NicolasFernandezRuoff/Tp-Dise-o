package ar.edu.utn.frba.dds.metaMapa.services.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoDTO;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IHechoService {

    /**
     * Guarda un nuevo hecho
     * @param hechoDTO hecho pasado por body
     * @return Mono<HechoDTO>
     */
    Mono<HechoDTO> saveHecho(HechoDTO hechoDTO);

    /**
     *
     * @return todos los hechos
     */
    Mono<List<HechoDTO>> findAll();
}
