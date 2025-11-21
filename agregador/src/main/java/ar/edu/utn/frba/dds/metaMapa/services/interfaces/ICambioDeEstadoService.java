package ar.edu.utn.frba.dds.metaMapa.services.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.SolicitudDeEliminacionOutputDTO;
import reactor.core.publisher.Mono;

public interface ICambioDeEstadoService {

    /**
     * Acepta una solicitud de eliminación por su ID.
     *
     * @param idSolicitud ID de la solicitud a aceptar.
     * @param idAdmin ID del administrador que acepta la solicitud.
     * @return Mono<SolicitudDeEliminacionOutputDTO> con la solicitud aceptada.
     */
    Mono<SolicitudDeEliminacionOutputDTO> accept(Long idSolicitud, Long idAdmin);

    /**
     * Rechaza una solicitud de eliminación por su ID.
     *
     * @param idSolicitud ID de la solicitud a rechazar.
     * @param idAdmin ID del administrador que rechaza la solicitud.
     * @return Mono<SolicitudDeEliminacionOutputDTO> con la solicitud rechazada.
     */
    Mono<SolicitudDeEliminacionOutputDTO> decline(Long idSolicitud, Long idAdmin);
}
