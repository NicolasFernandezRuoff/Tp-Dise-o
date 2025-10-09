package ar.edu.utn.frba.dds.metaMapa.service;

import ar.edu.utn.frba.dds.metaMapa.models.ContribuyenteDTO;
import reactor.core.publisher.Mono;

public interface IContribuyenteService {
    Mono<ContribuyenteDTO> obtenerContribuyente(Long idContribuyente);
}
