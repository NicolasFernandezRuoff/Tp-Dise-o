package ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.FuenteMapper;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.HechoMapper;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.util.List;

public abstract class FuenteHechosAdapter {

    protected WebClient webClient;

    protected FuenteHechosAdapter() {
        this.webClient = WebClient.create();
    }

    public List<Hecho> getHechos(String baseUrl, String resourcePath, LocalDateTime lastUpdate) {
        try {
            System.out.println(baseUrl + resourcePath);
            return webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .scheme("https")
                            .host(baseUrl)
                            .path(resourcePath + "/hechos")
                            .queryParam("lastUpdate", lastUpdate)
                            .build())
                    .retrieve()
                    .bodyToFlux(HechoInputDTO.class)
                    .map(h -> HechoMapper.toDomain(h, FuenteMapper.toDomain(h.getFuenteDTO())))
                    .collectList()
                    .block();
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener los hechos de la API", e);
        }
    }
}

