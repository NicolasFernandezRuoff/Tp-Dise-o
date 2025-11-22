package ar.edu.utn.frba.dds.metaMapa.services.port.impl;

import ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.services.port.AgregacionPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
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
    public void enviarHecho(HechoDTO hecho) { // Cambiar el tipo de retorno a void es más idiomático aquí
        System.out.println("=== [DINAMICA->AGREGADOR] Enviando hecho ===");
        System.out.println("URL completa: " + urlHechos);
        System.out.println("Hecho a enviar:");
        System.out.println("  - Título: " + hecho.getTitulo());
        System.out.println("  - Categoría: " + hecho.getCategoria());
        System.out.println("  - idFuente: " + hecho.getIdFuente());
        System.out.println("  - Origen: " + hecho.getOrigen());
        System.out.println("  - idHechoExterno: " + hecho.getIdHechoExterno());
        
        this.webClient.post()
                .uri(uriBuilder -> uriBuilder.path(urlHechos).build())
                .bodyValue(hecho)
                .retrieve()
                .bodyToMono(Void.class)
                .doOnError(error -> System.err.println("❌ Falló la llamada al enviar el hecho: " + error.getMessage())) // Opcional: para loguear
                .subscribe(
                        result -> {
                            // Acción en caso de éxito (el Mono<Void> completó)
                            System.out.println("✅ Hecho enviado exitosamente al agregador.");
                        },
                        error -> {
                            // Acción en caso de error
                            System.err.println("❌ Error al enviar el hecho al agregador: " + error.getMessage());
                            // Aquí puedes lanzar una excepción personalizada, reintentar, etc.
                            if (error instanceof WebClientResponseException) {
                                WebClientResponseException ex = (WebClientResponseException) error;
                                System.err.println("Status Code: " + ex.getStatusCode());
                                System.err.println("Response Body: " + ex.getResponseBodyAsString());
                            }
                        }
                );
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