package ar.edu.utn.frba.dds.metaMapa.models.adapters.apis;

import ar.edu.utn.frba.dds.metaMapa.models.Filtros.HechoFiltroDTO;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.ApiClientException;
import ar.edu.utn.frba.dds.metaMapa.models.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.mapper.*;
import ar.edu.utn.frba.dds.metaMapa.models.mapper.dto.APIResponse;
import ar.edu.utn.frba.dds.metaMapa.models.mapper.dto.ColeccionOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.mapper.dto.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.mapper.dto.SolicitudDeEliminacionDTO;
import io.sentry.Sentry;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public class CatedraAdapter implements Adapter {
    private final String apiKey;
    private final WebClient webClient;

    public CatedraAdapter(String url, String apiKey) {
        this.apiKey = apiKey;
        this.webClient = WebClient.builder().baseUrl(url).build();
    }

    @Override
    public Flux<Hecho> obteneHecho(HechoFiltroDTO filtros) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("")
                        .queryParam("page", filtros.getPagina())
                        .queryParam("per_page", filtros.getPageSize())
                        .build())
                .header("Authorization", "Bearer " + apiKey)
                .retrieve()
                .bodyToMono(APIResponse.class)
                .flatMapMany(response -> Flux.fromIterable(
                        response.getData().stream()
                                .map(data -> MapperProxy.hechoAPItoHecho(data, filtros.getId()))
                                .toList()
                ))
                .onErrorResume(error -> {
                    Sentry.captureException(error);
                    return Mono.error(new ApiClientException("Respuesta no esperada de la API", error));
                });
    }


    @Override
    public Flux<ColeccionOutputDTO> obtenerColecciones() {
        return null;
    }

    @Override
    public Flux<HechoDTO> obtenerColeccionesPorId(Long idColeccion) {
        return null;
    }

    @Override
    public Mono<Void> generarSolicitud(SolicitudDeEliminacionDTO solicitudEliminacionDTO) {
        return null;
    }
}
