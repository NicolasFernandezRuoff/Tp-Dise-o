package ar.edu.utn.frba.dds.metaMapa.controllers.interfaces;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.SolicitudDeEliminacionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.SolicitudDeEliminacionOutputDTO;
import reactor.core.publisher.Flux;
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
     * @param idAdmin ID del administrador (opcional, se puede obtener del authentication si no se proporciona).
     * @param authentication Objeto de autenticación para obtener el ID del administrador.
     * @return Mono<SolicitudDeEliminacionOutputDTO> con la solicitud actualizada.
     */
    Mono<SolicitudDeEliminacionOutputDTO> accept(Long id, Long idAdmin, org.springframework.security.core.Authentication authentication);

    /**
     * Rechaza una solicitud de eliminación por su ID.
     *
     * @param id ID de la solicitud a rechazar.
     * @param idAdmin ID del administrador (opcional, se puede obtener del authentication si no se proporciona).
     * @param authentication Objeto de autenticación para obtener el ID del administrador.
     * @return Mono<SolicitudDeEliminacionOutputDTO> con la solicitud actualizada.
     */
    Mono<SolicitudDeEliminacionOutputDTO> decline(Long id, Long idAdmin, org.springframework.security.core.Authentication authentication);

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
    Flux<SolicitudDeEliminacionOutputDTO> findAll();

    /**
     * Obtiene todas las solicitudes gestionadas por un administrador específico.
     *
     * @param idAdmin ID del administrador.
     * @return Mono<List<SolicitudDeEliminacionOutputDTO>> con las solicitudes gestionadas por el administrador.
     */
    Flux<SolicitudDeEliminacionOutputDTO> findByAdmin(Long idAdmin);
}