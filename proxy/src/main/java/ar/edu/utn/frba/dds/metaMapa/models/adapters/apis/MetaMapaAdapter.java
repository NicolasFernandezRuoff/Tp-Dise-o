package ar.edu.utn.frba.dds.metaMapa.models.adapters.apis;

import ar.edu.utn.frba.dds.metaMapa.dtos.ColeccionesOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.Filtros.HechoFiltroDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeEliminacionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.ApiClientException;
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
                .retrieve()
                .bodyToFlux(Hecho.class)
                .onErrorResume(error -> Mono.error(new ApiClientException("Respuesta no esperada al obtener hechos de otro MetaMapa", error)));
    }

    @Override
    public Flux<ColeccionesOutputDTO> obtenerColecciones() {
        return webClient.get()
                .uri( uriBuilder -> uriBuilder
                        .path("/colecciones")
                        .build())
                .retrieve()
                .bodyToFlux(ColeccionesOutputDTO.class)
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
