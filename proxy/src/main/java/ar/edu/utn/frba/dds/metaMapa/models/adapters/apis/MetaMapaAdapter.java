package ar.edu.utn.frba.dds.metaMapa.models.adapters.apis;

import ar.edu.utn.frba.dds.metaMapa.models.Filtros.HechoFiltroDTO;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.ApiClientException;
import ar.edu.utn.frba.dds.metaMapa.models.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.mapper.dto.ColeccionOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.mapper.dto.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.mapper.dto.SolicitudDeEliminacionDTO;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public class MetaMapaAdapter implements Adapter {
    private final String apiKey;
    private final WebClient webClient;

    public MetaMapaAdapter(String url, String apiKey) {
        this.apiKey = apiKey;
        this.webClient = WebClient.builder().baseUrl(url).build();
        System.out.println("URI: " + url);
    }

    public Flux<Hecho> obteneHecho(HechoFiltroDTO filtros) {
        System.out.println("obteneHecho");
        System.out.println("apiKey: " + this.apiKey);
        System.out.println("filtros: " + filtros);

        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/hechos")
                        .queryParam("categoria", filtros.getCategoria())
                        .queryParam("fechaReporteDesde", filtros.getFechaReporteDesde())
                        .queryParam("fechaReporteHasta", filtros.getFechaReporteHasta())
                        .queryParam("fechaAcontecimientoDesde", filtros.getFechaAcontecimientoDesde())
                        .queryParam("fechaAcontecimientoHasta", filtros.getFechaAcontecimientoHasta())
                        .queryParam("ubicacion", filtros.getUbicacion())
                        .build())
                .exchangeToFlux(response -> {
                    if (response.statusCode().is2xxSuccessful()) {
                        return response.bodyToFlux(Hecho.class);
                    } else {
                        return response.bodyToMono(String.class) // <- leo el body aunque sea error
                                .flatMapMany(errorBody -> {
                                    System.out.println("Error Body: " + errorBody);
                                    return Flux.error(new Exception(errorBody));
                                });
                    }
                });

    }

    @Override
    public Flux<ColeccionOutputDTO> obtenerColecciones() {
        return webClient.get()
                .uri( uriBuilder -> uriBuilder
                        .path("/colecciones")
                        .build())
                .retrieve()
                .bodyToFlux(ColeccionOutputDTO.class)
                .onErrorResume(error -> Mono.error(new ApiClientException("Respuesta no esperada al obtener colecciones de otro MetaMapa", error)));
    }

    @Override
    public Flux<HechoDTO> obtenerColeccionesPorId(Long idColeccion) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/colecciones/{idColecion}/hechos")
                        .build())
                .retrieve()
                .bodyToFlux(HechoDTO.class)
                .onErrorResume(error -> Mono.error(new ApiClientException("Respuesta no esperada al obtener colecciones por ID de otro MetaMapa", error)));
    }

    @Override
    public Mono<Void> generarSolicitud(SolicitudDeEliminacionDTO solicitudEliminacionDTO) {
        return webClient.post()
                .uri("/solicitudes")
                .bodyValue(solicitudEliminacionDTO)
                .retrieve()
                .bodyToMono(Void.class) // No esperamos respuesta
                .onErrorResume(error -> Mono.error(new ApiClientException("Respuesta no esperada al generar solicitudes al otro MetaMapa", error)));

    }

}
