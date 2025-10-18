package ar.edu.utn.frba.dds.metaMapa.service.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dto.SolicitudDeEliminacionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.SolicitudDeModificacionDTO;
import ar.edu.utn.frba.dds.metaMapa.service.ISolicitudesService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.util.UriBuilder;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class SolicitudesService implements ISolicitudesService {
    private final WebClient webClientAgregador;
    private final WebClient webClientDinamica;
    private final ContribuyenteService contribuyenteService;

    public SolicitudesService(
            @Value("${APIAgregacion.api.base-url}") String baseUrlAgregador,
            @Value("${APIDinamica.api.base-url}") String baseUrlDinamica,
            ContribuyenteService contribuyenteService
    ) {
        this.webClientAgregador = WebClient.builder().baseUrl(baseUrlAgregador).build();
        this.webClientDinamica = WebClient.builder().baseUrl(baseUrlDinamica).build();
        this.contribuyenteService = contribuyenteService;
    }

    @Override
    public Flux<SolicitudDeEliminacionDTO> obtenerSolicitudesEliminacion(){
        return webClientAgregador.get()
                .uri("/solicitudes")
                .retrieve()
                .onStatus(HttpStatusCode::isError, response -> {
                    if (response.statusCode() == HttpStatus.NOT_FOUND) {
                        return Mono.error(new RuntimeException("Endpoint /colecciones no encontrado"));
                    }
                    return Mono.error(new RuntimeException("Error al obtener colecciones: " + response.statusCode()));
                })
                .bodyToFlux(SolicitudDeEliminacionDTO.class)
                .doOnError(e -> System.err.println("Error al obtener colecciones: " + e.getMessage()));
    }

    @Override
    public Flux<SolicitudDeModificacionDTO> obtenerSolicitudesPendientes(Long idContribuyente) {
        return webClientDinamica.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/1/solicitudes")
                        .queryParam("idAdministrador", idContribuyente)
                        .build())
                .retrieve()
                .bodyToFlux(SolicitudDeModificacionDTO.class)
                .flatMap(solicitud -> {
                    Long idContrib = solicitud.getSolicitudDehecho().getIdContribuyente();

                    return contribuyenteService.obtenerContribuyente(idContrib)
                            .map(contribuyente -> {
                                solicitud.getSolicitudDehecho().setContribuyente(contribuyente);
                                return solicitud;
                            })
                            .defaultIfEmpty(solicitud);
                })
                .doOnError(e -> System.err.println("Error al obtener solicitudes: " + e.getMessage()));
    }

    @Override
    public Mono<SolicitudDeModificacionDTO> buscarSolicitudPorId(Long id) {
        return webClientDinamica.get()
                .uri("/1/solicitudes/{id}?idAdministrador=1", id) // reemplaza con la ruta correcta de tu API
                .retrieve()
                .bodyToMono(SolicitudDeModificacionDTO.class)
                .flatMap(solicitud -> {
                    Long idContribuyente = solicitud.getSolicitudDehecho().getIdContribuyente();
                    return contribuyenteService.obtenerContribuyente(idContribuyente)
                            .map(contribuyente -> {
                                solicitud.getSolicitudDehecho().setContribuyente(contribuyente);
                                return solicitud;
                            })
                            .defaultIfEmpty(solicitud);
                })
                .doOnError(e -> System.err.println("Error al buscar solicitud: " + e.getMessage()));
    }


    public Mono<SolicitudDeModificacionDTO> aprobarSolicitudPendiente(Long idFuente, Long idSolicitud, Long idAdministrador) {
        return webClientDinamica.post()
                .uri("/{idFuente}/solicitudes/{idSolicitud}/aceptacion?idAdministrador={idAdministrador}",
                        idFuente, idSolicitud, idAdministrador)
                .retrieve()
                .bodyToMono(SolicitudDeModificacionDTO.class)
                .doOnError(e -> System.err.println("Error al aprobar solicitud: " + e.getMessage()));
    }

    @Override
    public Mono<SolicitudDeModificacionDTO> rechazarSolicitudPendiente(Long idFuente, Long idSolicitud, Long idAdministrador) {
        return webClientDinamica.post()
                .uri("/{idFuente}/solicitudes/{idSolicitud}/rechazo?idAdministrador={idAdministrador}",
                        idFuente, idSolicitud, idAdministrador)
                .retrieve()
                .bodyToMono(SolicitudDeModificacionDTO.class)
                .doOnError(e -> System.err.println("Error al rechazar solicitud: " + e.getMessage()));
    }

    @Override
    public Mono<SolicitudDeEliminacionDTO> buscarSolicitudPorIdEliminacion(Long idSolicitud){
        return webClientAgregador.get()
                .uri("/solicitudes/{id}", idSolicitud) // reemplaza con la ruta correcta de tu API
                .retrieve()
                .bodyToMono(SolicitudDeEliminacionDTO.class)
                .flatMap(solicitud -> {
                    Long idContribuyente = solicitud.getIdContribuyente();
                    return contribuyenteService.obtenerContribuyente(idContribuyente)
                            .map(contribuyente -> {
                                solicitud.setContribuyente(contribuyente);
                                return solicitud;
                            })
                            .defaultIfEmpty(solicitud);
                })
                .doOnError(e -> System.err.println("Error al buscar solicitud: " + e.getMessage()));
    }

    @Override
    public Mono<SolicitudDeModificacionDTO> aprobarSolicitudEliminacion(Long idSolicitud) {
        return webClientDinamica.patch()
                .uri("/solicitudes/{idSolicitud}/aceptacion", idSolicitud)
                .retrieve()
                .bodyToMono(SolicitudDeModificacionDTO.class)
                .doOnError(e -> System.err.println("Error al aprobar solicitud: " + e.getMessage()));
    }

    @Override
    public Mono<SolicitudDeModificacionDTO> rechazarSolicitudEliminacion(Long idSolicitud) {
        return webClientDinamica.patch()
                .uri("/solicitudes/{idSolicitud}/cancelacion", idSolicitud)
                .retrieve()
                .bodyToMono(SolicitudDeModificacionDTO.class)
                .doOnError(e -> System.err.println("Error al rechazar solicitud: " + e.getMessage()));
    }

    @Override
    public Mono<SolicitudDeEliminacionDTO> crearSolicitudEliminacion(SolicitudDeEliminacionDTO solicitudDeEliminacionDTO) {
        return webClientAgregador.post()
                .uri("/solicitudes")
                .bodyValue(solicitudDeEliminacionDTO)
                .retrieve()
                .bodyToMono(SolicitudDeEliminacionDTO.class)
                .doOnNext(s -> System.out.println("Solicitud enviada correctamente: " + s))
                .onErrorResume(WebClientResponseException.class, e -> {
                    System.err.println("❌ Error al crear solicitud: " + e.getMessage());
                    System.err.println("📦 Respuesta del servidor: " + e.getResponseBodyAsString());
                    return Mono.empty(); // o podrías devolver Mono.error(new RuntimeException(...))
                });
    }

    @Override
    public Mono<Void> crearSolicitudDeModificacion(SolicitudDeModificacionDTO solicitudDeModificacionDTO) {
        return webClientDinamica.post()
                .uri("/1/solicitudes")
                .bodyValue(solicitudDeModificacionDTO)
                .retrieve()
                .bodyToMono(Void.class)
                .doOnError(e -> System.err.println("Error al crear solicitud de modificacion " + e.getMessage()));
    }

}
