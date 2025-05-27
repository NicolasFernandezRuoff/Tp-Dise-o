package ar.edu.utn.frba.dds.metaMapa.service.interfaces;

import ar.edu.utn.frba.dds.MetaMapa.solicitud.SolicitudDeEliminacion;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.SolicitudDeEliminacionDTO;
import reactor.core.publisher.Mono;

public interface ISolicitudService {

    Mono<SolicitudDeEliminacionDTO> create(SolicitudDeEliminacionDTO solicitudDTO);

    Mono<SolicitudDeEliminacionDTO> accept(Long id);
    Mono<SolicitudDeEliminacionDTO> decline(Long id);
}
