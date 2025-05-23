package ar.edu.utn.frba.dds.metaMapa.services.Impl;

import ar.edu.utn.frba.dds.MetaMapa.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.APIResponse;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.ubicacionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.ErrorHandler;
import ar.edu.utn.frba.dds.metaMapa.models.entities.ErroresPersonalizados.Hecho404;
import ar.edu.utn.frba.dds.metaMapa.models.repository.IAPIRepository;
import ar.edu.utn.frba.dds.metaMapa.models.utils.IdFuenteGenerador;
import ar.edu.utn.frba.dds.metaMapa.services.IAPIService;
import org.springframework.beans.factory.annotation.Value;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;


@Service
public class APIService implements IAPIService {
    private static final Logger logger = LoggerFactory.getLogger(APIService.class);
    private final String apiKey;
    private final WebClient webClient;
    private final ErrorHandler errorHandler;

    private final IAPIRepository apiRepository;
    private final Integer idFuente;
    public APIService(
            IAPIRepository ApiRepository,
            ErrorHandler errorHandler,
            @Value("${APICatedra.api.key}") String apiKey,
            @Value("${APICatedra.api.base-url}") String baseUrl){
        this.apiRepository = ApiRepository;
        this.apiKey = apiKey;
        this.webClient = WebClient.builder().baseUrl(baseUrl).build();
        this.idFuente = IdFuenteGenerador.generarId();
        this.errorHandler = errorHandler;
    }

    @Override
    public Mono<List<HechoOutputDTO>> buscarTodos(Integer id, LocalDateTime updatedAt, Integer pagina, Integer pageSize) { // TODO agregar filtro updeteDate
        logger.info("Haciendo el get de la Pagina: " + pagina);
        if (this.apiRepository.existePaginaDeFuente(id, pagina, pageSize))  // Verifico que lo buscado exista
            return this.apiRepository.obtenerHechosDeUnaPagina(id, pagina, pageSize);
        else
            return this.solicitarApi(id, pagina, pageSize);

        }



    private Mono<List<HechoOutputDTO>> solicitarApi(Integer id,Integer pagina,Integer pageSize) {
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
                        .map(this::buildDto)
                        .toList()
                )
                .doOnNext(hechos -> this.apiRepository.guardarHechos(id, pagina, hechos).subscribe()) // Se guardan los hechos sin dañar el return
                .doOnError(ErrorHandler::onErrorResume); // verificacion de error
    }

    @Override
    public Mono<HechoOutputDTO> eliminarUnHecho(Integer idFuente, Integer idHecho) {
        return this.apiRepository.eliminarPor(idFuente, idHecho)
                .switchIfEmpty(Mono.error(new Hecho404("No se encontró el hecho con ID: " + idHecho + " y fuente ID: " + idFuente)))
                .map(hecho -> {
                    hecho.setEliminado(true);
                    hecho.setUpdatedAt(LocalDate.now().atStartOfDay());
                    return hecho;
                });
    }


    private HechoOutputDTO buildDto(HechoInputDTO input){
        return HechoOutputDTO.builder()
                .idFuente(idFuente) // Ya que es la primera intancia bien conocida en el caso de metamapa no es asi
                .idHehco(input.getId())
                .titulo(input.getTitulo())
                .descripcion(input.getDescripcion())
                .categoria(input.getCategoria())
                .ubicacion(new ubicacionDTO(
                        input.getLatitud(),
                        input.getLongitud()
                ))
                .etiquetas(null)
                .fechaHecho(input.getFechaHecho())
                .fechaAlta(LocalDate.now().atStartOfDay())
                .origen(OrigenHecho.PROXY.name())
                .multimedia(null)
                .createdAt(input.getCreatedAt())
                .updatedAt(input.getUpdatedAt())
                .eliminado(false) // Prestablecido de base
                .build();
    }

}
