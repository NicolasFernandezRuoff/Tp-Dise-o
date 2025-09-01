package ar.edu.utn.frba.dds.metaMapa.services.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;

import java.util.List;

public interface IColeccionService {

    /**
     * Crea una nueva colección.
     *
     * @param coleccionInput DTO con los datos de la colección a crear.
     * @return Mono<ColeccionOutputDTO> con la colección creada.
     */
    Mono<ColeccionOutputDTO> createColeccion(ColeccionInputDTO coleccionInput);

    /**
     * Obtiene una colección por su ID.
     *
     * @param id ID de la colección.
     * @return Mono<ColeccionOutputDTO> con la colección encontrada.
     */
    Mono<ColeccionOutputDTO> getColeccion(String id);

    /**
     * Obtiene todas las colecciones existentes.
     *
     * @return Flux<ColeccionOutputDTO> con todas las colecciones.
     */
    Flux<ColeccionOutputDTO> getAllColecciones();

    /**
     * Actualiza una colección existente.
     *
     * @param id ID de la colección a actualizar.
     * @param coleccionInput Nuevos datos de la colección.
     * @return Mono<ColeccionOutputDTO> con la colección actualizada.
     */
    Mono<ColeccionOutputDTO> updateColeccion(String id, ColeccionInputDTO coleccionInput);

    /**
     * Elimina una colección.
     *
     * @param id ID de la colección a eliminar.
     * @return Mono<Void> indicando que la operación se completó.
     */
    Mono<Void> deleteColeccion(String id);

    /**
     * Agrega una fuente a una colección.
     *
     * @param id ID de la colección.
     * @param fuente Fuente a agregar.
     * @return Mono<ColeccionOutputDTO> con la colección actualizada.
     */
    Mono<ColeccionOutputDTO> agregarFuente(String id, FuenteDTO fuente);

    /**
     * Quita una fuente de una colección.
     *
     * @param id ID de la colección.
     * @param fuente Fuente a quitar.
     * @return Mono<ColeccionOutputDTO> con la colección actualizada.
     */
    Mono<ColeccionOutputDTO> quitarFuente(String id, FuenteDTO fuente);

    /**
     * Modifica el algoritmo de consenso de una colección.
     *
     * @param id ID de la colección.
     * @param algoritmoInput DTO con el nuevo algoritmo de consenso.
     * @return Mono<ColeccionOutputDTO> con la colección actualizada.
     */
    Mono<ColeccionOutputDTO> modificarAlgoritmoConsenso(String id, AlgoritmoConsensoInputDTO algoritmoInput);

    /**
     * Obtiene todos los hechos de una colección por su ID.
     *
     * @param idColeccion ID de la colección.
     * @return Mono<List<HechoDTO>> con todos los hechos de la colección.
     */
    Mono<List<HechoDTO>> getAllHechosByID(String idColeccion);
}