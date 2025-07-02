package ar.edu.utn.frba.dds.metaMapa.Services.Impl;

import ar.edu.utn.frba.dds.metaMapa.services.Impl.APIService;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.ApiClientException;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.RecursoNoEncontrado;
import ar.edu.utn.frba.dds.metaMapa.dtos.ColeccionesOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeEliminacionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.repository.IProxyRepository;
import ar.edu.utn.frba.dds.metaMapa.models.utils.IdFuenteGenerador;
import ar.edu.utn.frba.dds.metaMapa.services.IMetaMapaService;
import ar.edu.utn.frba.dds.metaMapa.Services.Impl.APIService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class MetaMapaService implements IMetaMapaService {
    private static final Logger logger = LoggerFactory.getLogger(APIService.class);
    private IProxyRepository proxyRepository;

    public MetaMapaService(IProxyRepository proxyRepository ) {
        this.proxyRepository = proxyRepository;
    }

    @Override
    public Flux<HechoDTO> obtenerTodosHechosOtroMetaMapa(LocalDateTime fecha) {
        List<Long> todosLosIds = this.proxyRepository.obtenerIdFuentes();
        List<Flux<HechoDTO>> todosHechosMetamapa = new ArrayList<>();
        for (Long IdCliente : todosLosIds) { // Si no hay fuentes no deberia entrar al for por lo tanto no es necesario mockear la llamad
            Flux<HechoDTO> hechos = this.obtenerHechosPorIdMetaMapa(IdCliente, null, null, null, null, null, null);
            todosHechosMetamapa.add(hechos);
        }
        return Flux.merge(todosHechosMetamapa);
    }


    // Solicito (/GET) todos los hechos
    @Override
    public Flux<HechoDTO> obtenerHechosPorIdMetaMapa(Long idFuente, String categoria,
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
                .bodyToFlux(HechoDTO.class)
                .onErrorResume(error -> Mono.error(new ApiClientException("Respuesta no esperada al obtener hechos de otro MetaMapa", error)));
    }

    // Solicito (/GET) todas las colecciones sin importar las fuentes
    @Override
    public  Flux<ColeccionesOutputDTO> obtenerColeccionesPorIdMetaMapa(Long idFuente){
        WebClient client = this.buildWebClient(idFuente);
        return client.get()
                .uri( uriBuilder -> uriBuilder
                        .path("/colecciones")
                        .build())
                .retrieve()
                .bodyToFlux(ColeccionesOutputDTO.class)
                .onErrorResume(error -> Mono.error(new ApiClientException("Respuesta no esperada al obtener colecciones de otro MetaMapa", error)));
    }

    @Override
    public Flux<HechoDTO> obtenerHechosPorIdMetaMapaYIdColeccion(Long idFuente, Long idColecion){
        WebClient client = this.buildWebClient(idFuente);
        return client.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/colecciones/{idColecion}/hechos")
                        .build())
                .retrieve()
                .bodyToFlux(HechoDTO.class)
                .onErrorResume(error -> Mono.error(new ApiClientException("Respuesta no esperada al obtener colecciones por ID de otro MetaMapa", error)));
    }

    @Override
    public  Mono<Void> generarSolicitudDeEliminacion(Long idFuente, SolicitudDeEliminacionDTO solicitudEliminacionDTO) {
        WebClient client = this.buildWebClient(idFuente);
        return client.post()
                .uri("/solicitudes")
                .bodyValue(solicitudEliminacionDTO)
                .retrieve()
                .bodyToMono(Void.class) // No esperamos respuesta
                .onErrorResume(error -> Mono.error(new ApiClientException("Respuesta no esperada al generar solicitudes al otro MetaMapa", error)));
    }

    @Override
    public Mono<Long> agregarPath(String baseUrl){
        Long IdFuenteNueva = IdFuenteGenerador.generarId();
        this.proxyRepository.guardarPath(IdFuenteNueva, baseUrl);
        return Mono.just(IdFuenteNueva); // Id fuente nueva
    }


    private WebClient buildWebClient(Long idFuente) {
        if (!this.proxyRepository.existeUnPath(idFuente)){
            Mono.error(new RecursoNoEncontrado("No se econtro hechos asociado a la fuente ID: " + idFuente));
        }
        String baseUrl = this.proxyRepository.pathdPor(idFuente);
        System.out.println("BASE URL DEL TP A GETEAR:" + baseUrl);
        return WebClient.builder().baseUrl(baseUrl).build();
    }
}
