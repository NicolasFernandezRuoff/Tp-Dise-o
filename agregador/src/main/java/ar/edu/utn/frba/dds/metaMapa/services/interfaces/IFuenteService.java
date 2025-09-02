package ar.edu.utn.frba.dds.metaMapa.services.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.FuenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteHashCode;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoHashCode;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IFuenteService {

    /**
     * Busca una fuente por su hash code.
     *
     * @param f Fuente con hash code a buscar.
     * @return Mono<FuenteDTO> con la fuente encontrada.
     */
    Mono<FuenteDTO> findByFuenteHashCode(FuenteHashCode f);

    /**
     * Envía información de un hecho eliminado al sistema Dinámica.
     *
     * @param idHecho ID del hecho eliminado.
     * @return Mono<Void> que se completa cuando la operación finaliza.
     */
    Mono<Void> sendDeletedHechoToDinamica(Long idHecho);

    /**
     * Guarda una nueva fuente.
     *
     * @param f Fuente a guardar.
     * @return Mono<FuenteDTO> con la fuente guardada.
     */
    Mono<FuenteDTO> saveFuente(FuenteDTO f);

    /**
     * Elimina una fuente.
     *
     * @param f Fuente a eliminar.
     * @return Mono<Void> indicando que la operación se completó.
     */
    Mono<Void> deleteFuente(FuenteDTO f);

    /**
     * Obtiene todas las fuentes existentes.
     *
     * @return Mono<List<Fuente>> con la lista de todas las fuentes.
     */
    Mono<List<Fuente>> findAllFuentes();

    /**
     * Obtiene el último id existente de las fuentes estáticas.
     *
     * @return Mono<Long>
     */
    Mono<Long> getLastIdEstatica();
}

