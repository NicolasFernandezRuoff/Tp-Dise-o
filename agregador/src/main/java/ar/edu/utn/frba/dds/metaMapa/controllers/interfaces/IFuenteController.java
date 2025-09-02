package ar.edu.utn.frba.dds.metaMapa.controllers.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.FuenteDTO;
import org.springframework.web.bind.annotation.PathVariable;
import reactor.core.publisher.Mono;

public interface IFuenteController {

    /**
     * Guarda una nueva fuente en la base de datos.
     *
     * @param f Objeto FuenteDTO con los datos de la fuente a guardar.
     * @return Mono<FuenteDTO> con la fuente guardada.
     */
    Mono<FuenteDTO> save(FuenteDTO f);

    /**
     * Elimina una fuente por su ID.
     *
     * @param id ID de la fuente a eliminar.
     * @return Mono<Void> indicando la finalización de la operación.
     */
    Mono<Void> delete(@PathVariable Long id);

    /**
     * Busca una fuente por su hash code.
     *
     * @param id Hash code de la fuente.
     * @return Mono<FuenteDTO> con la fuente encontrada.
     */
    Mono<FuenteDTO> findByFuenteHashCode(@PathVariable Long id);

    /**
     * Devuelve el último id estatico asignado
     *
     * @return Mono<Long>
     */
    Mono<Long> getLastIdEstatica();
}
