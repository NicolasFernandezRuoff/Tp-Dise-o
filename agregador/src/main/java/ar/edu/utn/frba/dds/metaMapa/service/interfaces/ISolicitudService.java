package ar.edu.utn.frba.dds.metaMapa.service.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeEliminacionDTO;
import reactor.core.publisher.Mono;

import java.util.List;

public interface ISolicitudService {

    Mono<SolicitudDeEliminacionDTO> create(SolicitudDeEliminacionDTO solicitudDTO);

    Mono<SolicitudDeEliminacionDTO> accept(Long id);
    Mono<SolicitudDeEliminacionDTO> decline(Long id);
    Mono<List<SolicitudDeEliminacionDTO>> findAll();
}
