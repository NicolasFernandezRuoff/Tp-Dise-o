package ar.edu.utn.frba.dds.metaMapa.service.impl.clients;

import ar.edu.utn.frba.dds.metaMapa.hechos.Categoria;
import ar.edu.utn.frba.dds.metaMapa.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.repository.IAgregacionRepository;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IAgregacionService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IClient;
import lombok.Setter;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;


public abstract class AbstractClient implements IClient {
    private final WebClient webClient;
    private final IAgregacionRepository agregacionRepository;
    @Setter
    private String PATH_API ;
    private LocalDateTime ultimaActualizacion =  LocalDateTime.now();

    public AbstractClient(IAgregacionRepository agregacionRepository,
                          String baseUrl) {
        this.webClient = WebClient.builder().baseUrl(baseUrl).build();
        this.agregacionRepository = agregacionRepository;
    }

    public Mono<Void> actualizarHechos() {
        return obtenerHechosDeApi()
                .flatMap(hechos -> { // Desempaqueta el mono, es decir, iteramos sobre la lista de hechos
                    if (hechos.isEmpty()) {
                        return Mono.empty(); // No hacemos nada
                    }

                    return Flux.fromIterable(hechos) // Pasa a asíncrono toda operación de cada objeto dentro
                            .concatMap(agregacionRepository::save) // Guarda cada hecho secuencialmente
                            .then(Mono.fromRunnable(this::actualizarUltimaModificacion)); // Solo actualizamos la fecha si hubo hechos
                });
    }

    public Mono<List<Hecho>> obtenerHechosDeApi() {
        try {
            return webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path(PATH_API + "/hechos")
                            //.queryParam("key", apiKey)
                            .queryParam("lastUpdate", ultimaActualizacion)
                            .build())
                    .retrieve()
                    .bodyToFlux(HechoDTO.class) // El Json que llega lo deserealiza y lo convierte en un HechoDTO (tienen que tener misma info)
                    .map(res -> Hecho.builder()
                            .idFuente(res.getIdFuente())
                            .titulo(res.getTitulo())
                            .descripcion(res.getDescripcion())
                            .categoria(res.getCategoria())
                            .ubicacion(res.getUbicacion())
                            .fechaAcontecimiento(res.getFechaAcontecimiento())
                            .etiquetas(res.getEtiquetas())
                            .origen(res.getOrigen())
                            .multimedia(res.getMultimedia())
                            .id(res.getIdHecho())
                            .build()
                    )
                    .collectList(); // Convertís el Flux<Hecho> en Mono<List<Hecho>>
        } catch (Exception e) {
            return Mono.error(new RuntimeException("Error al obtener el hecho de la API", e));
        }
    }
    public void actualizarUltimaModificacion() {
        this.ultimaActualizacion = LocalDateTime.now();
    }
}
