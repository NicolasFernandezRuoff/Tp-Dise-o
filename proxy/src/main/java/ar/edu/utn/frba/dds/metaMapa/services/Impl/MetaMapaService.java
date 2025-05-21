package ar.edu.utn.frba.dds.metaMapa.services.Impl;

import ar.edu.utn.frba.dds.metaMapa.models.dtos.ColeccionesOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.SolicitudEliminacion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.WebErrorHandler;
import ar.edu.utn.frba.dds.metaMapa.services.IMetaMapaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class MetaMapaService implements IMetaMapaService {
    private static final Logger logger = LoggerFactory.getLogger(APIService.class);
    private WebErrorHandler errorHandler = new WebErrorHandler();

    public MetaMapaService(WebErrorHandler errorHandler) {
        this.errorHandler = errorHandler;
    }

    // Solicito (/GET) todos los hechos
    @Override
    public Mono<List<HechoOutputDTO>> obtenerHechosOtroMetaMapa(String baseUrl, String categoria,
                                                                String fechaReporteDesde, String fechaReporteHasta,
                                                                String fechaAcontecimientoDesde, String fechaAcontecimientoHasta,
                                                                String ubicacion) {

        WebClient client = this.buildWebClient(baseUrl);
        return client.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/hechos")
                        .queryParam("categoria", categoria)
                        .queryParam("fechaReporteDesde", fechaReporteDesde)
                        .queryParam("fechaReporteHasta", fechaReporteHasta)
                        .queryParam("fechaAcontecimientoDesde", fechaAcontecimientoDesde)
                        .queryParam("fechaAcontecimientoHasta", fechaAcontecimientoHasta)
                        .queryParam("ubicacion", ubicacion)
                        .build())
                .retrieve()
                .bodyToFlux(HechoOutputDTO.class)
                .collectList()
                .doOnError(WebErrorHandler::onErrorResume);
    }

    // Solicito (/GET) todas las colecciones sin importar las fuentes
    @Override
    public  Mono<List<ColeccionesOutputDTO>> obtenerColeccionesOtorMetaMapa(String baseUrl){
        WebClient client = this.buildWebClient(baseUrl);
        return client.get()
                .uri( uriBuilder -> uriBuilder
                        .path("/colecciones")
                        .build())
                .retrieve()
                .bodyToFlux(ColeccionesOutputDTO.class)
                .collectList()
                .doOnError(WebErrorHandler::onErrorResume);
    }

    @Override
    public Mono<List<HechoOutputDTO>> obtenerHechosPorIdDeColeccion (String baseUrl, String id){
        WebClient client = this.buildWebClient(baseUrl);
        return client.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/colecciones/{id}/hechos")
                        .build(id))
                .retrieve()
                .bodyToFlux(HechoOutputDTO.class)
                .collectList()
                .doOnError(WebErrorHandler::onErrorResume);
    }

    @Override
    public  Mono<Void> generarSolicitudDeEliminacion(String baseUrl, SolicitudEliminacion solicitudEliminacion) {
        WebClient client = this.buildWebClient(baseUrl);
        return client.post()
                .uri("/solicitudes")
                .bodyValue(solicitudEliminacion)
                .retrieve()
                .onStatus(HttpStatusCode::isError, this.errorHandler :: handle)
                .bodyToMono(Void.class) // No esperamos respuesta
                .onErrorResume(WebErrorHandler::onErrorResume);
    }


    private WebClient buildWebClient(String baseUrl) {
        return WebClient.builder().baseUrl(baseUrl).build();
    }
}
