<<<<<<< HEAD
package ar.edu.utn.frba.dds.metaMapa.services.Impl;


import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoDTO;
=======
package ar.edu.utn.frba.dds.metaMapa.Services.Impl;


import ar.edu.utn.frba.dds.metaMapa.adapters.IAPIAdapter;
import ar.edu.utn.frba.dds.metaMapa.dtos.HechoDTO;
>>>>>>> E3-consenso
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.dtos.externos.APIResponse;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.ApiClientException;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.RecursoNoEncontrado;
import ar.edu.utn.frba.dds.metaMapa.models.repository.IApiHechoRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repository.IProxyRepository;
import ar.edu.utn.frba.dds.metaMapa.models.utils.IdFuenteGenerador;
import ar.edu.utn.frba.dds.metaMapa.Mapper;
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
<<<<<<< HEAD
    private final WebClient webClientAgregacion;
    private String pushBase = "/api/agregacion/fuentes";

=======
    
>>>>>>> E3-consenso
    private final IApiHechoRepository hechosRepository;
    private final IProxyRepository proxyRepository;
    private final Long idFuente;
    private final IAPIAdapter apiResponseAdapter; // Inyectar por constructor
    
    
    public APIService(
<<<<<<< HEAD
            IApiHechoRepository ApiRepository,
            IProxyRepository proxyRepository,
            @Value("${APICatedra.api.key}") String apiKey,
            @Value("${APICatedra.api.base-url}") String baseUrl,
            @Value("${APIAgregacion.api.base-url}") String baseUrlAgregacion){

=======
        IApiHechoRepository ApiRepository,
        IProxyRepository proxyRepository,
        IAPIAdapter apiResponseAdapter,
        @Value("${APICatedra.api.key}") String apiKey,
        @Value("${APICatedra.api.base-url}") String baseUrl
    
    ) {
        
>>>>>>> E3-consenso
        this.hechosRepository = ApiRepository;
        this.proxyRepository = proxyRepository;
        this.apiKey = apiKey;
        this.webClient = WebClient.builder().baseUrl(baseUrl).build();
        this.idFuente = IdFuenteGenerador.generarId();
<<<<<<< HEAD
        this.webClientAgregacion = WebClient.builder().baseUrl(baseUrlAgregacion).build();
    }


=======
        this.apiResponseAdapter = apiResponseAdapter;
    }
    
>>>>>>> E3-consenso
    @Override
    public Flux<HechoDTO> obtenerHechos(LocalDateTime updatedAt) {
        Flux<Hecho> hechos = this.hechosRepository.obtenerHechos(updatedAt);
        return hechos.map(Mapper::hechoToHechoDTO);
    }
    
    @Override
    public Flux<HechoDTO> obtenerHechosAPI(Long idFuente, LocalDateTime updatedAt, Integer pagina, Integer pageSize) {
        if (this.hechosRepository.existeHechoCargado(idFuente, pageSize)) {  // Verifico que lo buscado exista
            Flux<Hecho> hechos = this.hechosRepository.obtenerHechosDeUnaPagina(idFuente, pagina, pageSize, updatedAt);
            return hechos.map(Mapper::hechoToHechoDTO);
        } else
            return Flux.error(new RecursoNoEncontrado("No se econtro hechos asociado a la fuente ID: " + idFuente));
    }
    
    @Override
    public Mono<HechoDTO> marcarHechoComoEliminar(Long idFuente, Long idHecho) {
        return this.hechosRepository.eliminarPor(idFuente, idHecho)
            .switchIfEmpty(Mono.error(new RecursoNoEncontrado("No se encontró el hecho con ID: " + idHecho + " en la fuente con ID: " + idFuente)))
            .map(hecho -> {
                hecho.setEliminado(true);
                hecho.setUpdateAt(LocalDateTime.now());
                return Mapper.hechoToHechoDTO(hecho);
            });
    }
    
    @Override
    public Mono<HechoDTO> obtenerHechoPorId(Long idFuente, Long idHecho) {
        return this.hechosRepository.obtenerHechoPor(idFuente, idHecho)
            .map(Mapper::hechoToHechoDTO)
            .switchIfEmpty(Mono.error(new RecursoNoEncontrado("No se encontró el hecho con ID: " + idHecho + " y fuente ID: " + idFuente)));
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
    
    private Flux<Hecho> obtenerTodosLosHechos(Long id, Integer pagina, Integer pageSize) {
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
    
    private Mono<List<Hecho>> solicitarApi(Long id, Integer pagina, Integer pageSize) {
        // Inicia una peticion HTTP GET usando WebClient.
        return webClient.get()
            // Construye la URI para la solicitud, incluyendo los parametros de paginacion.
            .uri(uriBuilder -> uriBuilder
                .path("")
                .queryParam("page", pagina)
                .queryParam("per_page", pageSize)
                .build())
            .header("Authorization", "Bearer " + apiKey) // se autentifica
            .retrieve()
            .bodyToMono(APIResponse.class)
            .map(response -> apiResponseAdapter.adapterGetHechosAPI(response, id) //<-- Uso del adapter
            )
            .doOnNext(hechos -> this.hechosRepository.guardarHechos(id, hechos).subscribe())
            .onErrorResume(error -> Mono.error(new ApiClientException("Respuesta no esperada de la API", error)));
    }
}
    /*
    // La funcion retorna un Mono que contiene una lista de Hechos obtenidos de la API.
    // Recibe el id de la fuente, la pagina actual y el tamaño de la pagina.
    private Mono<List<Hecho>> solicitarApi2(Long id,Integer pagina,Integer pageSize) {
        // Inicia una peticion HTTP GET usando WebClient.
        return webClient.get()
            // Construye la URI para la solicitud, incluyendo los parametros de paginacion.
                .uri(uriBuilder -> uriBuilder
                        .path("")
                        .queryParam("page", pagina)
                        .queryParam("per_page", pageSize)
                        .build())
                .header("Authorization", "Bearer " + apiKey) // se autentifica
                // Ejecuta la solicitud y prepara la respuesta.
                .retrieve()
                // Convierte la respuesta HTTP en un objeto APIResponse de forma reactiva.
                .bodyToMono(APIResponse.class)
                //Toma el objeto APIResponse y obtiene su lista de datos.
                .map(response -> response.getData().stream() // Map al DTO necesitado para agregacion
                        // Mapea cada elemento de los datos a un objeto Hecho usando el mapper.
                        .map(data -> Mapper.hechoAPItoHecho(data, id))
                        // Convierte el stream a una lista.
                        .toList()
                )
                // Cuando se obtienen los hechos, los guarda en el repositorio
                .doOnNext(hechos -> this.hechosRepository.guardarHechos(id, hechos).subscribe()) // Se guardan los hechos sin dañar el return
            // Si ocurre un error, lo transforma en una excepción personalizada.
            .onErrorResume(error -> Mono.error(new ApiClientException("Respuesta no esperada de la API", error)));
    }
<<<<<<< HEAD

    @Override
    public Mono<Void> pushBaseFuente() {
        FuenteDTO fuente = Mapper.fuenteToFuenteDTO(idFuente, "api/proxies/fuentes/", OrigenHecho.PROXY);
        return webClientAgregacion.post().uri(uriBuilder -> uriBuilder.path(pushBase).build())
                .bodyValue(fuente)
                .retrieve()
                .bodyToMono(Void.class)
                .doOnError(error -> System.err.println("Error al hacer POST: " + error.getMessage()));

    }
}
=======
    /*
>>>>>>> E3-consenso
