package ar.edu.utn.frba.dds.metaMapa.services.interfaces.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.HechoOutputDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
    Mono<HechoOutputDTO> saveHecho(HechoInputDTO hechoDTO);

    /**
     * Obtiene todos los hechos existentes.
     *
     * @return Flux<HechoDTO> con todos los hechos.
     */
    Flux<HechoOutputDTO> findAll();

    /**
     * Obtiene todos los hechos de un contribuyente por su email.
     *
     * @param email Email del contribuyente
     * @return Flux<HechoOutputDTO> con los hechos del contribuyente
     */

    /**
     * Obtiene todos los hechos de un contribuyente por su ID.
     *
     * @param idContribuyente ID del contribuyente
     * @return Flux<HechoOutputDTO> con los hechos del contribuyente
     */
    Mono<Page<HechoOutputDTO>> findAllByContribuyenteId(Long idContribuyente, Pageable pageable);

    Flux<HechoOutputDTO> saveAll(List<HechoInputDTO> hechoDTOs);
}
