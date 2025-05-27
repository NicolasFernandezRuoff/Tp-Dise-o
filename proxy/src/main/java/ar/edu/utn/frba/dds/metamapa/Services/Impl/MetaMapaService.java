package ar.edu.utn.frba.dds.metaMapa.services.impl;

import ar.edu.utn.frba.dds.metaMapa.exceptions.errorHandler.ErrorHandler;
import ar.edu.utn.frba.dds.metaMapa.exceptions.errorHandler.Errores.Error404;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.ColeccionesOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.SolicitudEliminacion;
import ar.edu.utn.frba.dds.metaMapa.models.repository.IProxyRepository;
import ar.edu.utn.frba.dds.metaMapa.models.utils.IdFuenteGenerador;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class MetaMapaService implements ar.edu.utn.frba.dds.metaMapa.services.IMetaMapaService {
    private static final Logger logger = LoggerFactory.getLogger(APIService.class);
    private ErrorHandler errorHandler = new ErrorHandler();
    private IProxyRepository proxyRepository;

    public MetaMapaService(ErrorHandler errorHandler, IProxyRepository proxyRepository ) {
        this.errorHandler = errorHandler;
        this.proxyRepository = proxyRepository;
    }

    @Override
    public Flux<HechoOutputDTO> obtenerTodosHechosOtroMetaMapa(LocalDateTime fecha) {
        List<Integer> todosLosIds = this.proxyRepository.obtenerIdFuentes();
        List<Flux<HechoOutputDTO>> todosHechosMetamapa = new ArrayList<>();
        for (Integer IdCliente : todosLosIds) { // Si no hay fuentes no deveria entrar al for por lo tanto no es necesario mockear la llamad
            Flux<HechoOutputDTO> hechos = this.obtenerHechosOtroMetaMapa(IdCliente, null, null, null, null, null, null);
            todosHechosMetamapa.add(hechos);
        }
        return Flux.merge(todosHechosMetamapa);
    }


    // Solicito (/GET) todos los hechos
    @Override
    public Flux<HechoOutputDTO> obtenerHechosOtroMetaMapa(Integer idFuente, String categoria,
                                                          String fechaReporteDesde, String fechaReporteHasta,
                                                          String fechaAcontecimientoDesde, String fechaAcontecimientoHasta,
                                                          String ubicacion) {

        WebClient client = this.buildWebClient(idFuente);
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
                .doOnError(ErrorHandler::onErrorResume);
    }

    // Solicito (/GET) todas las colecciones sin importar las fuentes
    @Override
    public  Flux<ColeccionesOutputDTO> obtenerColeccionesOtorMetaMapa(Integer idFuente){
        WebClient client = this.buildWebClient(idFuente);
        return client.get()
                .uri( uriBuilder -> uriBuilder
                        .path("/colecciones")
                        .build())
                .retrieve()
                .bodyToFlux(ColeccionesOutputDTO.class)
                .doOnError(ErrorHandler::onErrorResume);
    }

    @Override
    public Flux<HechoOutputDTO> obtenerHechosPorIdDeColeccion(Integer idFuente, Integer idColecion){
        WebClient client = this.buildWebClient(idFuente);
        return client.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/colecciones/{idColecion}/hechos")
                        .build())
                .retrieve()
                .bodyToFlux(HechoOutputDTO.class)
                .doOnError(ErrorHandler::onErrorResume);
    }

    @Override
    public  Mono<Void> generarSolicitudDeEliminacion(Integer idFuente, SolicitudEliminacion solicitudEliminacion) {
        WebClient client = this.buildWebClient(idFuente);
        return client.post()
                .uri("/solicitudes")
                .bodyValue(solicitudEliminacion)
                .retrieve()
                .onStatus(HttpStatusCode::isError, this.errorHandler :: handleMono)
                .bodyToMono(Void.class) // No esperamos respuesta
                .onErrorResume(ErrorHandler::onErrorResumeMono);
    }

    @Override
    public Mono<Integer> agregarPath(String baseUrl){
        int IdFuenteNueva = IdFuenteGenerador.generarId();
        this.proxyRepository.guardarPath(IdFuenteNueva, baseUrl);
        return Mono.just(IdFuenteNueva); // Id fuente nueva
    }


    private WebClient buildWebClient(Integer idFuente) {
        if (!this.proxyRepository.existeUnPath(idFuente)){
            Mono.error(new Error404("No se econtro hechos asociado a la fuente ID: " + idFuente));
        }
        String baseUrl = this.proxyRepository.pathdPor(idFuente);
        return WebClient.builder().baseUrl(baseUrl).build();
    }
}
