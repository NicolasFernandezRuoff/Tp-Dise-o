package ar.edu.utn.frba.dds.metaMapa.services.impl;


import ar.edu.utn.frba.dds.metaMapa.models.dtos.externos.DataHechoAPI;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Ubicacion;
import ar.edu.utn.frba.dds.metaMapa.models.exceptions.errorHandler.ErrorHandler;
import ar.edu.utn.frba.dds.metaMapa.models.exceptions.errorHandler.Errores.Error404;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.externos.APIResponse;
import ar.edu.utn.frba.dds.metaMapa.models.repository.IApiHechoRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repository.IProxyRepository;
import ar.edu.utn.frba.dds.metaMapa.models.utils.IdFuenteGenerador;
import ar.edu.utn.frba.dds.metaMapa.services.IAPIService;
import org.springframework.beans.factory.annotation.Value;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.time.LocalDateTime;
import java.util.List;


@Service
public class APIService implements IAPIService {
    private static final Logger logger = LoggerFactory.getLogger(APIService.class);
    private final String apiKey;
    private final WebClient webClient;
    private final ErrorHandler errorHandler;

    private final IApiHechoRepository hechosRepository;
    private final IProxyRepository proxyRepository;
    private final Long idFuente;

    public APIService(
            IApiHechoRepository ApiRepository,
            IProxyRepository proxyRepository,
            ErrorHandler errorHandler,
            @Value("${APICatedra.api.key}") String apiKey,
            @Value("${APICatedra.api.base-url}") String baseUrl){

        this.hechosRepository = ApiRepository;
        this.proxyRepository = proxyRepository;
        this.apiKey = apiKey;
        this.webClient = WebClient.builder().baseUrl(baseUrl).build();
        this.idFuente = IdFuenteGenerador.generarId();
        this.errorHandler = errorHandler;
    }

    @Override
    public Flux<HechoDTO> obtenerHechos(LocalDateTime updatedAt){
        return this.hechosRepository.obtenerHechos(updatedAt);
    }

    @Override
    public Flux<HechoDTO> obtenerHechosAPI(Long idFuente, LocalDateTime updatedAt, Integer pagina, Integer pageSize) {
        if (this.hechosRepository.existeHechoCargado(idFuente, pageSize))  // Verifico que lo buscado exista
            return this.hechosRepository.obtenerHechosDeUnaPagina(idFuente, pagina, pageSize, updatedAt);
        else
            return Flux.error(new Error404("No se econtro hechos asociado a la fuente ID: " + idFuente));
    }

    @Override
    public Mono<HechoDTO> marcarHechoComoEliminar(Long idFuente, Long idHecho) {
        return this.hechosRepository.eliminarPor(idFuente, idHecho)
                .switchIfEmpty(Mono.error(new Error404("No se encontró el hecho con ID: " + idHecho + " en la fuente con ID: " + idFuente)))
                .map(hecho -> {
                    hecho.setEliminado(true);
                    hecho.setUpdateAt(LocalDateTime.now());
                    return hecho;
                });
    }

    @Override
    public Mono<HechoDTO> obtenerHechoPorId(Long idFuente, Long idHecho) {
        return this.hechosRepository.obtenerHechoPor(idFuente, idHecho)
                .switchIfEmpty(Mono.error(new Error404("No se encontró el hecho con ID: " + idHecho + " y fuente ID: " + idFuente)));
    }

    @Override
    public Mono<Void> actualizarHechos(Long id, Integer pagina, Integer pageSize) {
        return obtenerTodosLosHechos(id, pagina, pageSize)
                .collectList()
                .flatMap(hechos -> {
                    if (hechos.isEmpty()) {
                        return Mono.empty();
                    } else {
                        return this.hechosRepository.actualizarHechos(id, hechos);
                    }
                });
    }

    private Mono<List<HechoDTO>> solicitarApi(Long id,Integer pagina,Integer pageSize) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("")
                        .queryParam("page", pagina)
                        .queryParam("per_page", pageSize)
                        .build())
                .header("Authorization", "Bearer " + apiKey) // se autentifica
                .retrieve()
                .bodyToMono(APIResponse.class)
                .map(response -> response.getData().stream() // Map al DTO necesitado para agregacion
                        .map(this::mapperAPItoHechoDTO)
                        .toList()
                )
                .doOnNext(hechos -> this.hechosRepository.guardarHechos(id, hechos).subscribe()) // Se guardan los hechos sin dañar el return
                .doOnError(ErrorHandler::onErrorResume); // verificacion de error
    }

    private Flux<HechoDTO> obtenerTodosLosHechos(Long id, Integer pagina, Integer pageSize) {
        return this.solicitarApi(id, pagina, pageSize)
                .flatMapMany(hechos -> {
                    if (hechos.isEmpty()) {
                        return Flux.empty();
                    } else {
                        return Flux.fromIterable(hechos)
                                .concatWith(obtenerTodosLosHechos(id, pagina + 1, pageSize));
                    }
                });
    }

    private HechoDTO mapperAPItoHechoDTO(DataHechoAPI apiResponse){
        Categoria categoria = new Categoria(apiResponse.getCategoria());
        Ubicacion ubicacion = new Ubicacion(apiResponse.getLatitud(), apiResponse.getLongitud());
        return HechoDTO.builder()
                .idFuente(idFuente)
                .idHecho(apiResponse.getId())
                .titulo(apiResponse.getTitulo())
                .descripcion(apiResponse.getDescripcion())
                .categoria(categoria)
                .ubicacion(ubicacion)
                .etiquetas(null)
                .fechaAcontecimiento(apiResponse.getFecha_hecho())
                .fechaAlta(apiResponse.getCreated_at())
                .origen(OrigenHecho.PROXY)
                .multimedia(null)
                .updateAt(apiResponse.getUpdated_at())
                .eliminado(false)
                .build();
    }
}