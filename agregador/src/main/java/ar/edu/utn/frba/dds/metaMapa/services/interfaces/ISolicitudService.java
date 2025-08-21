package ar.edu.utn.frba.dds.metaMapa.services.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeEliminacion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeEliminacionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeEliminacionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeEliminacionOutputDTO;
import reactor.core.publisher.Mono;

import java.util.List;

public interface ISolicitudService {

    Mono<SolicitudDeEliminacionOutputDTO> create(SolicitudDeEliminacionInputDTO solicitudDTO);

    Mono<SolicitudDeEliminacionOutputDTO> accept(Long id);
    Mono<SolicitudDeEliminacionOutputDTO> decline(Long id);
    Mono<List<SolicitudDeEliminacionOutputDTO>> findAll();

    // SolicitudDeEliminacionOutputDTO solicitudToOutputDTO(SolicitudDeEliminacion solicitud);
}
