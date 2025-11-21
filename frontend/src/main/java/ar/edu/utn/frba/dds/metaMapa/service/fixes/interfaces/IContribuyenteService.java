package ar.edu.utn.frba.dds.metaMapa.service.fixes.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ContribuyenteDTO;
import reactor.core.publisher.Mono;

public interface IContribuyenteService {
    Mono<ContribuyenteDTO> obtenerContribuyente(Long idContribuyente);
    Mono<ContribuyenteDTO> obtenerContribuyentePorEmail(String email);
    Mono<ContribuyenteDTO> crearUsuario(ContribuyenteDTO contribuyente);
}

