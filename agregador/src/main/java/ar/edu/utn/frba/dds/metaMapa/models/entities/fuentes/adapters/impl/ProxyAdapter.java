package ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.ColeccionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.FuenteHechosAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.ProxyColeccionAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.ColeccionMapper;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;

public class ProxyAdapter extends FuenteHechosAdapter implements ProxyColeccionAdapter {

    public ProxyAdapter(String baseUrl, String resourcePath) {
        super(baseUrl, resourcePath);
    }

    // resourcePath: blablabla/api/proxies/fuentes/{id}/colecciones
    @Override
    public Mono<List<Coleccion>> getColecciones() {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(resourcePath + "/colecciones")
                        .build())
                .retrieve()
                .bodyToFlux(ColeccionInputDTO.class)
                .map(ColeccionMapper::toDomain)
                .collectList();
    }

}

