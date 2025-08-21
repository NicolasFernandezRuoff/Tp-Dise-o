package ar.edu.utn.frba.dds.metaMapa.controller;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeEliminacionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeEliminacionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeEliminacionOutputDTO;
import reactor.core.publisher.Mono;

import java.util.List;


public interface ISolicitudController {
    Mono<SolicitudDeEliminacionOutputDTO> create(SolicitudDeEliminacionInputDTO solicitud);
    Mono<SolicitudDeEliminacionOutputDTO> accept(Long id);
    Mono<SolicitudDeEliminacionOutputDTO> decline(Long id);
    Mono<SolicitudDeEliminacionOutputDTO> findById(Long id);
    Mono<List<SolicitudDeEliminacionOutputDTO>> findAll();
}