package ar.edu.utn.frba.dds.metaMapa.models.adapters.apis;

import ar.edu.utn.frba.dds.metaMapa.models.Filtros.HechoFiltroDTO;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.ApiClientException;
import ar.edu.utn.frba.dds.metaMapa.models.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.mapper.dto.ColeccionOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.mapper.dto.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.mapper.dto.SolicitudDeEliminacionDTO;
import io.sentry.Sentry;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public class MetaMapaAdapter implements Adapter {
    private final String apiKey;
    private final WebClient webClient;

    public MetaMapaAdapter(String url, String apiKey) {
        this.apiKey = apiKey;
        this.webClient = WebClient.builder().baseUrl(url).build();
        System.out.println("======================================");
        System.out.println("URI: " + url);
        System.out.println("======================================");
    }

    public Flux<Hecho> obteneHecho(HechoFiltroDTO filtros) {

        return webClient.get()
                .uri(uriBuilder -> {
                    var builder = uriBuilder.path("/hechos");

                    if (filtros.getCategoria() != null)
                        builder.queryParam("categoria", filtros.getCategoria());

                    if (filtros.getFechaReporteDesde() != null)
                        builder.queryParam("fechaReporteDesde", filtros.getFechaReporteDesde());

                    if (filtros.getFechaReporteHasta() != null)
                        builder.queryParam("fechaReporteHasta", filtros.getFechaReporteHasta());

                    if (filtros.getFechaAcontecimientoDesde() != null)
                        builder.queryParam("fechaAcontecimientoDesde", filtros.getFechaAcontecimientoDesde());

                    if (filtros.getFechaAcontecimientoHasta() != null)
                        builder.queryParam("fechaAcontecimientoHasta", filtros.getFechaAcontecimientoHasta());

                    if (filtros.getUbicacion() != null)
                        builder.queryParam("ubicacion", filtros.getUbicacion());

                    return builder.build();
                })
                .exchangeToFlux(response -> {
                    if (response.statusCode().is2xxSuccessful()) {
                        return response.bodyToFlux(Hecho.class);
                    } else {
                        return response.bodyToMono(String.class)
                                .flatMapMany(errorBody -> {
                                    Exception ex = new Exception("Error al llamar a la API externa: " + errorBody);
                                    Sentry.captureException(ex);
                                    return Flux.error(ex);
                                });
                    }
                });
    }

    @Override
    public Flux<ColeccionOutputDTO> obtenerColecciones() {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder.path("/colecciones").build())
                .retrieve()
                .bodyToFlux(ColeccionOutputDTO.class)
                .doOnNext(coleccion -> System.out.println("Colección recibida: " + coleccion))
                .onErrorResume(error -> {
                    Sentry.captureException(error);
                    return Mono.error(new ApiClientException("Respuesta no esperada al obtener colecciones de otro MetaMapa", error)
                    );
                });
    }

    @Override
    public Flux<HechoDTO> obtenerColeccionesPorId(Long idColeccion) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/navegacion/colecciones/{idColeccion}/hechos/irrestrictos")
                        .build(idColeccion))
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<HechoDTO>>() {})
                .flatMapMany(Flux::fromIterable)
                .doOnNext(h -> System.out.println("Hecho recibido: " + h))
                .onErrorResume(error -> {
                    Sentry.captureException(error);
                    return  Mono.error(new ApiClientException("Respuesta no esperada al obtener hechos por ID de otro MetaMapa", error));
                });
    }

    @Override
    public Mono<Void> generarSolicitud(SolicitudDeEliminacionDTO solicitudEliminacionDTO) {
        return webClient.post()
                .uri("/solicitudes")
                .bodyValue(solicitudEliminacionDTO)
                .retrieve()
                .bodyToMono(Void.class) // No esperamos respuesta
                .onErrorResume(error -> {
                    Sentry.captureException(error);
                    return Mono.error(new ApiClientException("Respuesta no esperada al generar solicitudes al otro MetaMapa", error));
                });

    }

}
