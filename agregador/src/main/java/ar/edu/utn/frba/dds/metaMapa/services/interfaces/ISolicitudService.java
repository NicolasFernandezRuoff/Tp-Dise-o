package ar.edu.utn.frba.dds.metaMapa.services.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.SolicitudDeEliminacionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.SolicitudDeEliminacionOutputDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface ISolicitudService {

    /**
     * Crea una nueva solicitud de eliminación.
     *
     * @param solicitudDTO DTO con los datos de la solicitud.
     * @return Mono<SolicitudDeEliminacionOutputDTO> con la solicitud creada.
     */
    Mono<SolicitudDeEliminacionOutputDTO> create(SolicitudDeEliminacionInputDTO solicitudDTO);

    /**
     * Obtiene todas las solicitudes de eliminación.
     *
     * @return Mono<List<SolicitudDeEliminacionOutputDTO>> con la lista de solicitudes.
     */
    Flux<SolicitudDeEliminacionOutputDTO> findAll();

    /**
     * Crea una nueva solicitud de eliminación.
     *
     * @param id de la solicitud.
     * @return Mono<SolicitudDeEliminacionOutputDTO> de la solicitud buscada.
     */
    Mono<SolicitudDeEliminacionOutputDTO> findById(Long id);

    /**
     * Obtiene todas las solicitudes gestionadas por un administrador específico.
     *
     * @param idAdmin ID del administrador.
     * @return Mono<List<SolicitudDeEliminacionOutputDTO>> con las solicitudes gestionadas por el administrador.
     */
    Flux<SolicitudDeEliminacionOutputDTO> findByAdmin(Long idAdmin);

    Flux<SolicitudDeEliminacionOutputDTO> findAllByIdContribuyente(Long idContribuyente);

    Flux<SolicitudDeEliminacionOutputDTO> findAllSolicitudesPendientes();
}