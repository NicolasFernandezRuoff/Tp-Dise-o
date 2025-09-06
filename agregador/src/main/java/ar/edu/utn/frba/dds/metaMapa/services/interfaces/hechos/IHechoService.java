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
     * Guarda un nuevo hecho.
     *
     * @param hechoDTO DTO con los datos del hecho a guardar.
     * @return Mono<HechoDTO> con el hecho guardado.
     */
    Mono<HechoDTO> saveHecho(HechoDTO hechoDTO);

    /**
     * Obtiene todos los hechos existentes.
     *
     * @return Mono<List<HechoDTO>> con todos los hechos.
     */
    Mono<List<HechoDTO>> findAll();

    /**
     * Obtiene todos los hechos de una fuente específica.
     *
     * @param idFuente ID de la fuente.
     * @param origen Origen del hecho.
     * @return Flux<HechoDTO> con los hechos encontrados.
     */
    Flux<HechoDTO> findHechosByFuente(Long idFuente, OrigenHecho origen);

    /**
     * Busca un hecho por su clave única.
     *
     * @param hechoKey Clave del hecho.
     * @return Mono<Hecho> con el hecho encontrado.
     */
    Mono<Hecho> findHechoByHechoKey(HechoHashCode hechoKey);

    /**
     * Busca un hecho por su id
     *
     * @param id
     * @return Mono<Hecho>
     */
    Mono<Hecho> findById(Long id);
}
