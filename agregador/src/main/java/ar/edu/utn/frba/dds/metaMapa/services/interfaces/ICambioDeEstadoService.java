package ar.edu.utn.frba.dds.metaMapa.services.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.SolicitudDeEliminacionOutputDTO;
import reactor.core.publisher.Mono;

public interface ICambioDeEstadoService {
    Mono<SolicitudDeEliminacionOutputDTO> accept(Long idSolicitud);
    Mono<SolicitudDeEliminacionOutputDTO> decline(Long idSolicitud);
}
