package ar.edu.utn.frba.dds.metaMapa.service.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dto.FuenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.FuenteProxy;
import ar.edu.utn.frba.dds.metaMapa.service.IFuenteService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class FuenteService implements IFuenteService {
    private final WebClient webClientEstatica;
    private final WebClient webClientAgregador;
    private final WebClient webClientProxy;


    public FuenteService(
            @Value("${APIAgregacion.api.base-url}") String baseUrlAgregador,
            @Value("${APIEstatica.api.base-url}") String baseUrlEstatica,
            @Value("${APIProxy.api.base-url}") String baseUrlProxy
    ) {
        this.webClientEstatica = WebClient.builder().baseUrl(baseUrlEstatica).build();
        this.webClientAgregador = WebClient.builder().baseUrl(baseUrlAgregador).build();
        this.webClientProxy = WebClient.builder().baseUrl(baseUrlProxy).build();
    }

    @Override
    public Mono<Void> crearFuente(FuenteDTO fuenteDTO, FilePart archivo){
        // Si existe archivo es CSV sino es Proxy
        Mono<FuenteDTO> fuentePrincipal;

        if (archivo != null) {
            fuentePrincipal = crearFuenteEstatica(fuenteDTO, archivo);
            fuenteDTO.setTipoFuente("ESTATICA");
        } else {
            fuentePrincipal = crearFuenteProxy(fuenteDTO);
        }
        return fuentePrincipal.flatMap(fuenteResultado -> crearFuenteAgregador(fuenteResultado));
    }

    private Mono<FuenteDTO> crearFuenteEstatica(FuenteDTO fuenteDTO, FilePart archivo){
        MultipartBodyBuilder builder = new MultipartBodyBuilder();
        builder.part("file", archivo);
        builder.part("tipoLector", "CSV");

        return webClientEstatica.post()
                .uri("/path")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(BodyInserters.fromMultipartData(builder.build()))
                .retrieve()
                .bodyToMono(Long.class)
                .map(idFuente -> {
                    fuenteDTO.setIdExterno(idFuente);
                    return fuenteDTO;
                });

    }
    private Mono<FuenteDTO> crearFuenteProxy(FuenteDTO fuenteDTO){
        FuenteProxy input = new FuenteProxy();
        input.setTipoFuente("METAMAPA");
        input.setUrl(fuenteDTO.getPath());
        input.setApiKey(fuenteDTO.getApiKey()); // cuando la tengas, la agregás acá

        return webClientProxy.post()
                .uri("/fuentes")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(input)
                .retrieve()
                .bodyToMono(Long.class)
                .map(idFuente -> {
                    fuenteDTO.setIdExterno(idFuente);
                    return fuenteDTO;
                });
    }
    private Mono<Void> crearFuenteAgregador(FuenteDTO fuenteDTO) {
        return webClientAgregador.post()
                .uri("/fuentes")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(fuenteDTO) // usamos directamente tu FuenteDTO
                .retrieve()
                .bodyToMono(Void.class); // aunque no nos interese el resultado
    }
}
