package ar.edu.utn.frba.dds.metaMapa.models.adapters.pushBase;


import ar.edu.utn.frba.dds.metaMapa.models.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.models.mapper.dto.FuenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.mapper.MapperProxy;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

public class PushBaseAgregacion implements IPushBaseAdapter {
    private final WebClient webClient;
    private String pushBase = "/api/agregacion/fuentes";

    public PushBaseAgregacion(String url) {
        this.webClient = WebClient.builder().baseUrl(url).build();
    }

    @Override
    public Mono<Void> notificarPushBase(Long idFuente, String urlFuente) {
        System.out.println("Notificando a agregador");
        FuenteDTO fuente = MapperProxy.fuenteToFuenteDTO(idFuente, "api/proxies/fuentes/", OrigenHecho.PROXY);
        return webClient.post().uri(uriBuilder -> uriBuilder.path(pushBase).build())
                .bodyValue(fuente)
                .retrieve()
                .bodyToMono(Void.class)
                .doOnError(error -> System.err.println("Error al hacer POST: " + error.getMessage()));

    }


}
