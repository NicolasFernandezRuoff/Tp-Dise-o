package ar.edu.utn.frba.dds.metaMapa.services.interfaces.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.HechoOutputDTO;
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
     * @return Mono<List<HechoDTO>> con todos los hechos.
     */
    Mono<List<HechoOutputDTO>> findAll();

    /**
     * Obtiene todos los hechos de un contribuyente por su email.
     *
     * @param email Email del contribuyente
     * @return Mono<List<HechoOutputDTO>> con los hechos del contribuyente
     */
    Mono<List<HechoOutputDTO>> findByContribuyenteEmail(String email);

    /**
     * Obtiene todos los hechos de un contribuyente por su ID.
     *
     * @param idContribuyente ID del contribuyente
     * @return Mono<List<HechoOutputDTO>> con los hechos del contribuyente
     */
    Mono<List<HechoOutputDTO>> findByContribuyenteId(Long idContribuyente);

    Flux<HechoOutputDTO> saveAll(List<HechoInputDTO> hechoDTOs);
}
