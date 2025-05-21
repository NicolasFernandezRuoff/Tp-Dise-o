package ar.edu.utn.frba.dds.metaMapa.services.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.services.IEstaticaService;
import reactor.core.publisher.Mono;

import java.util.List;

public class EstaticaService implements IEstaticaService {

    @Override
    public Mono<List<HechoOutputDTO>> obternerHehcosEstatica(String path) {

        return null;
    }
}
