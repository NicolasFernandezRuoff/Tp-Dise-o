package ar.edu.utn.frba.dds.metaMapa.controller;
import ar.edu.utn.frba.dds.MetaMapa.solicitud.SolicitudDeEliminacion;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.SolicitudDeEliminacionDTO;
import reactor.core.publisher.Mono;

import java.util.List;


public interface ISolicitudController {
    Mono<SolicitudDeEliminacionDTO> create(SolicitudDeEliminacionDTO solicitud);
    Mono<SolicitudDeEliminacionDTO> accept(Long id);
    Mono<SolicitudDeEliminacionDTO> decline(Long id);
    Mono<SolicitudDeEliminacionDTO> findById(Long id);
    Mono<List<SolicitudDeEliminacionDTO>> findAll();
}