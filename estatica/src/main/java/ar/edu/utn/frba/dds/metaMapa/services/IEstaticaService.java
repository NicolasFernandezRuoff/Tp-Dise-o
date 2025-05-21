package ar.edu.utn.frba.dds.metaMapa.services;

import ar.edu.utn.frba.dds.MetaMapa.fuentes.dtos.HechoOutputDTO;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IEstaticaService {
    Mono<List<HechoOutputDTO>> obternerHehcosEstatica(String pathDataSet);
}
