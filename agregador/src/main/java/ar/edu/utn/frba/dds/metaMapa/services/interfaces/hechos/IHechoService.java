package ar.edu.utn.frba.dds.metaMapa.services.interfaces.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoHashCode;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import reactor.core.publisher.Flux;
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

    Flux<HechoDTO> findHechosByFuente(Long idFuente, OrigenHecho origen);
    Mono<Hecho> findHechoByHechoKey(HechoHashCode hechoKey);
}
