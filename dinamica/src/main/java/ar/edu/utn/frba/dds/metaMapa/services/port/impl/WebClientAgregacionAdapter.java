package ar.edu.utn.frba.dds.metaMapa.services.port.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs.FuenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.utils.MapperDinamica;
import ar.edu.utn.frba.dds.metaMapa.services.port.AgregacionPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
public class WebClientAgregacionAdapter implements AgregacionPort {

    private final WebClient webClient;
    private final String urlFuentes;
    private final String urlHechos;
    private final String urlFuentesDinamica;

    public WebClientAgregacionAdapter(@Value("${APIAgregacion.api.base-url}") String baseUrl,
                                      @Value("${APIAgregacion.api.url.fuentes}") String urlFuentes,
                                      @Value("${APIAgregacion.api.url.hechos}") String urlHechos,
                                      @Value("${APIDinamica.api.url.fuentes}") String urlFuentesDinamica) {
        this.webClient = WebClient.builder().baseUrl(baseUrl).build();
        this.urlFuentes = urlFuentes;
        this.urlHechos = urlHechos;
        this.urlFuentesDinamica = urlFuentesDinamica;
    }

    @Override
    public Void enviarHecho(HechoDTO hecho) {
        this.webClient.post()
                .uri(uriBuilder -> uriBuilder.path(urlHechos).build())
                .bodyValue(hecho)
                .retrieve()
                .bodyToMono(Void.class)
                .subscribe();
        return null;
    }

    @Override
    public Mono<Void> registrarFuente(Long idFuente) {
//        FuenteDTO fuente = MapperDinamica.fuenteToFuenteDTO(idFuente, urlFuentesDinamica, OrigenHecho.DINAMICA);
//        return webClient.post().uri(uriBuilder -> uriBuilder.path(urlFuentes).build())
//                .bodyValue(fuente)
//                .retrieve()
//                .bodyToMono(Void.class)
//                .doOnError(error -> System.err.println("Error al hacer POST hacia agregacion: " + error.getMessage()));
    return null;
    }
}