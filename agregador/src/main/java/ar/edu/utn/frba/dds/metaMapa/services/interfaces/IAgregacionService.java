package ar.edu.utn.frba.dds.metaMapa.service.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoDTO;
import reactor.core.publisher.Mono;

import java.util.List;

// Agrupa el Service de todos las otras 3 Service y tiene la lógica propia del Service de su propia REST
public interface IAgregacionService {

    Mono<HechoDTO> saveHecho(HechoDTO hechoDTO);
    Mono<FuenteDTO> saveFuente(FuenteDTO fuenteDTO);
    Mono<Void> actualizarHechosModificados();
    // Mono<HechoDTO> findHechoById(Long id);
    Mono<List<HechoDTO>> findAll();
    // Mono<List<HechoDTO>> findById(String id);

    // Métodos nuevos para API administrativa - Gestión de hechos por colección
    /**
     * Obtiene todos los hechos de una colección específica
     * @param coleccionId ID de la colección
     * @return Lista de hechos de la colección
     */
    Mono<List<HechoDTO>> getHechosByColeccion(String coleccionId);

    /**
     * Obtiene solo los hechos consensuados de una colección
     * @param coleccionId ID de la colección
     * @return Lista de hechos consensuados
     */
    Mono<List<HechoDTO>> getHechosConsensuados(String coleccionId);

    /**
     * Obtiene solo los hechos NO consensuados de una colección
     * @param coleccionId ID de la colección
     * @return Lista de hechos no consensuados
     */
    Mono<List<HechoDTO>> getHechosNoConsensuados(String coleccionId);

    /**
     * Obtiene hechos de una colección con filtros opcionales
     * @param coleccionId ID de la colección
     * @param consensuado Filtro por estado de consenso (null = todos)
     * @return Lista de hechos filtrados
     */
    Mono<List<HechoDTO>> getHechosByColeccionConFiltro(String coleccionId, Boolean consensuado);
}
