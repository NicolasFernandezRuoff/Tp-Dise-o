package ar.edu.utn.frba.dds.metaMapa.service.interfaces;

import ar.edu.utn.frba.dds.metaMapa.dtos.AlgoritmoConsensoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.dtos.ColeccionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.dtos.ColeccionOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.keys.FuenteKey;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface IColeccionService {
    
    /**
     * Crea una nueva colección
     * @param coleccionInput Datos de la colección a crear
     * @return Colección creada
     */
    Mono<ColeccionOutputDTO> createColeccion(ColeccionInputDTO coleccionInput);
    
    /**
     * Obtiene una colección por su ID
     * @param id ID de la colección
     * @return Colección encontrada
     */
    Mono<ColeccionOutputDTO> getColeccion(String id);
    
    /**
     * Obtiene todas las colecciones
     * @return Lista de todas las colecciones
     */
    Flux<ColeccionOutputDTO> getAllColecciones();
    
    /**
     * Actualiza una colección existente
     * @param id ID de la colección a actualizar
     * @param coleccionInput Nuevos datos de la colección
     * @return Colección actualizada
     */
    Mono<ColeccionOutputDTO> updateColeccion(String id, ColeccionInputDTO coleccionInput);
    
    /**
     * Elimina una colección
     * @param id ID de la colección a eliminar
     * @return Void cuando se completa la eliminación
     */
    Mono<Void> deleteColeccion(String id);
    
    /**
     * Agrega una fuente a una colección
     * @param id ID de la colección
     * @param fuenteKey Fuente a agregar
     * @return Colección actualizada
     */
    Mono<ColeccionOutputDTO> agregarFuente(String id, FuenteKey fuenteKey);
    
    /**
     * Quita una fuente de una colección
     * @param id ID de la colección
     * @param fuenteKey Fuente a quitar
     * @return Colección actualizada
     */
    Mono<ColeccionOutputDTO> quitarFuente(String id, FuenteKey fuenteKey);
    
    /**
     * Modifica el algoritmo de consenso de una colección
     * @param id ID de la colección
     * @param algoritmoInput DTO con el nuevo algoritmo de consenso
     * @return Colección actualizada
     */
    Mono<ColeccionOutputDTO> updateAlgoritmoConsenso(String id, AlgoritmoConsensoInputDTO algoritmoInput);
} 