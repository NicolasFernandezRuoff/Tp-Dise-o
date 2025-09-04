package ar.edu.utn.frba.dds.metaMapa.controllers.interfaces;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.SolicitudDeEliminacionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.SolicitudDeEliminacionOutputDTO;
import reactor.core.publisher.Mono;

import java.util.List;

public interface ISolicitudController {

    /**
     * Crea una nueva solicitud de eliminación.
     *
     * @param solicitud Objeto SolicitudDeEliminacionInputDTO con los datos de la solicitud.
     * @return Mono<SolicitudDeEliminacionOutputDTO> con la solicitud creada.
     */
    Mono<SolicitudDeEliminacionOutputDTO> create(SolicitudDeEliminacionInputDTO solicitud);

    /**
     * Acepta una solicitud de eliminación por su ID.
     *
     * @param id ID de la solicitud a aceptar.
     * @return Mono<SolicitudDeEliminacionOutputDTO> con la solicitud actualizada.
     */
    Mono<SolicitudDeEliminacionOutputDTO> accept(Long id);

    /**
     * Rechaza una solicitud de eliminación por su ID.
     *
     * @param id ID de la solicitud a rechazar.
     * @return Mono<SolicitudDeEliminacionOutputDTO> con la solicitud actualizada.
     */
    Mono<SolicitudDeEliminacionOutputDTO> decline(Long id);

    /**
     * Obtiene una solicitud de eliminación por su ID.
     *
     * @param id ID de la solicitud a consultar.
     * @return Mono<SolicitudDeEliminacionOutputDTO> con la solicitud encontrada.
     */
    Mono<SolicitudDeEliminacionOutputDTO> findById(Long id);

    /**
     * Obtiene todas las solicitudes de eliminación.
     *
     * @return Mono<List<SolicitudDeEliminacionOutputDTO>> con la lista de todas las solicitudes.
     */
    Mono<List<SolicitudDeEliminacionOutputDTO>> findAll();
}