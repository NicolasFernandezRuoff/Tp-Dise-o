package ar.edu.utn.frba.dds.metaMapa.services.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.FuenteInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.FuenteOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteHashCode;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IFuenteService {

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
    Mono<FuenteOutputDTO> saveFuente(FuenteInputDTO f);

    /**
     * Elimina una fuente.
     *
     * @param id Fuente a eliminar.
     * @return Mono<Void> indicando que la operación se completó.
     */
    Mono<Void> deleteFuente(Long id);

    /**
     * Obtiene todas las fuentes existentes.
     *
     * @return Mono<List<Fuente>> con la lista de todas las fuentes.
     */
    Mono<List<Fuente>> findAllFuentes();


    Mono<List<HechoInputDTO>> findHechosByFuente(Long id);

}

