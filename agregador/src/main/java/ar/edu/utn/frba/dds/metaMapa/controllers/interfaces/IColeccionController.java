package ar.edu.utn.frba.dds.metaMapa.controllers.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.AlgoritmoConsensoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.ColeccionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.FuenteInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.ColeccionOutputDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Interfaz que define las operaciones del controlador para la gestión de colecciones.
 * Expone los endpoints CRUD y operaciones adicionales relacionadas con fuentes y
 * algoritmos de consenso.
 */
public interface IColeccionController {

    /**
     * Crea una nueva colección.
     *
     * @param coleccionInput DTO con los datos de entrada de la colección.
     * @return Mono que emite el DTO de salida con la colección creada.
     */
    Mono<ColeccionOutputDTO> crearColeccion(ColeccionInputDTO coleccionInput);

    /**
     * Obtiene una colección por su identificador.
     *
     * @param id identificador de la colección.
     * @return Mono que emite el DTO de salida con los datos de la colección encontrada.
     */
    Mono<ColeccionOutputDTO> obtenerColeccion(Long id);

    /**
     * Lista todas las colecciones disponibles.
     *
     * @return Flux que emite los DTO de salida de todas las colecciones.
     */
    Flux<ColeccionOutputDTO> listarColecciones();

    /**
     * Modifica una colección existente.
     *
     * @param id             identificador de la colección a modificar.
     * @param coleccionInput DTO con los nuevos datos de la colección.
     * @return Mono que emite el DTO de salida con la colección actualizada.
     */
    Mono<ColeccionOutputDTO> modificarColeccion(Long id, ColeccionInputDTO coleccionInput);

    /**
     * Elimina una colección por su identificador.
     *
     * @param id identificador de la colección a eliminar.
     * @return Mono vacío que indica la finalización de la operación.
     */
    Mono<Void> eliminarColeccion(Long id);

    /**
     * Modifica el algoritmo de consenso asociado a una colección.
     *
     * @param id             identificador de la colección.
     * @param algoritmoInput DTO con los datos del algoritmo de consenso.
     * @return Mono que emite el DTO de salida con la colección actualizada.
     */
    Mono<ColeccionOutputDTO> modificarAlgoritmoConsenso(Long id, AlgoritmoConsensoInputDTO algoritmoInput);

    /**
     * Agrega una fuente a una colección existente.
     *
     * @param id     identificador de la colección.
     * @param fuente DTO con los datos de la fuente a agregar.
     * @return Mono que emite el DTO de salida con la colección actualizada.
     */
    Mono<ColeccionOutputDTO> agregarFuente(Long id, FuenteInputDTO fuente);

    /**
     * Quita una fuente de una colección existente.
     *
     * @param id     identificador de la colección.
     * @param fuente DTO con los datos de la fuente a quitar.
     * @return Mono que emite el DTO de salida con la colección actualizada.
     */
    Mono<ColeccionOutputDTO> quitarFuente(Long id, FuenteInputDTO fuente);
}
