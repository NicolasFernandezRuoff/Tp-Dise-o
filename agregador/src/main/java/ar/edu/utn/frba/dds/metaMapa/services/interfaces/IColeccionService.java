package ar.edu.utn.frba.dds.metaMapa.services.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.AlgoritmoConsensoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.ColeccionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.FuenteInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.ColeccionOutputDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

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
    Mono<ColeccionOutputDTO> getColeccion(Long id);

    /**
     * Obtiene todas las colecciones existentes.
     *
     * @return Flux<ColeccionOutputDTO> con todas las colecciones.
     */
    Flux<ColeccionOutputDTO> getAllColecciones();

    /**
     * Actualiza una colección existente.
     *
     * @param coleccionInput Nuevos datos de la colección.
     * @return Mono<ColeccionOutputDTO> con la colección actualizada.
     */
    Mono<ColeccionOutputDTO> updateColeccion(ColeccionInputDTO coleccionInput);

    /**
     * Elimina una colección.
     *
     * @param id ID de la colección a eliminar.
     * @return Mono<Void> indicando que la operación se completó.
     */
    Mono<Void> deleteColeccion(Long id);

    /**
     * Agrega una fuente a una colección.
     *
     * @param id ID de la colección.
     * @param fuente Fuente a agregar.
     * @return Mono<ColeccionOutputDTO> con la colección actualizada.
     */
    Mono<ColeccionOutputDTO> agregarFuente(Long id, FuenteInputDTO fuente);

    /**
     * Quita una fuente de una colección.
     *
     * @param id ID de la colección.
     * @param fuente Fuente a quitar.
     * @return Mono<ColeccionOutputDTO> con la colección actualizada.
     */
    Mono<ColeccionOutputDTO> quitarFuente(Long id, FuenteInputDTO fuente);

    /**
     * Modifica el algoritmo de consenso de una colección.
     *
     * @param id ID de la colección.
     * @param algoritmoInput DTO con el nuevo algoritmo de consenso.
     * @return Mono<ColeccionOutputDTO> con la colección actualizada.
     */
    Mono<ColeccionOutputDTO> modificarAlgoritmoConsenso(Long id, AlgoritmoConsensoInputDTO algoritmoInput);



    Mono<String> obtenerFoto(Long id);

    Mono<Long> getCantidadHechosDe(        Long id,
                                           List<String> categorias,
                                           List<String> titulos,
                                           List<String> provincias,
                                           List<String> municipios,
                                           List<String> localidades,
                                           String fechaInicio,
                                           String fechaFin);
}