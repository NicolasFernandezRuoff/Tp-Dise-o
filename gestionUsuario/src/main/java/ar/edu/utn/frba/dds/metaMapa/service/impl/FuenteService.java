package ar.edu.utn.frba.dds.metaMapa.service.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dto.FuenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.FuenteOutputAgregador;
import ar.edu.utn.frba.dds.metaMapa.models.dto.FuenteProxy;
import ar.edu.utn.frba.dds.metaMapa.models.enums.TipoFuente;
import ar.edu.utn.frba.dds.metaMapa.service.IFuenteService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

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
    public Mono<Void> crearFuente(FuenteDTO fuenteDTO, MultipartFile archivo) {
        Mono<FuenteDTO> fuentePrincipal;

        if (archivo != null && !archivo.isEmpty()) {
            fuenteDTO.setTipoFuente("ESTATICA");
            fuenteDTO.setPath("/api/estaticas/fuentes");
            fuentePrincipal = crearFuenteEstatica(fuenteDTO, archivo);
        } else {
            fuenteDTO.setTipoFuente("PROXY");
            fuenteDTO.setPath("/api/proxies/fuentes");
            fuentePrincipal = crearFuenteProxy(fuenteDTO);
        }

        return fuentePrincipal
                .flatMap(this::crearFuenteAgregador)
                .doOnError(err -> System.err.println("Error creando fuente: " + err.getMessage()));
    }

    private Mono<FuenteDTO> crearFuenteEstatica(FuenteDTO fuenteDTO, MultipartFile archivo) {
        return Mono.fromCallable(() -> {
                    Path tempFile = Files.createTempFile("fuente-", archivo.getOriginalFilename());
                    Files.copy(archivo.getInputStream(), tempFile, StandardCopyOption.REPLACE_EXISTING);

                    MultipartBodyBuilder builder = new MultipartBodyBuilder();
                    builder.part("file", new FileSystemResource(tempFile.toFile()))
                            .filename(archivo.getOriginalFilename())
                            .contentType(MediaType.parseMediaType(archivo.getContentType() != null ? archivo.getContentType() : "text/csv"));
                    builder.part("tipoLector", "CSV");

                    return builder.build();
                })
                .flatMap(parts ->
                        webClientEstatica.post()
                        .uri("/path")
                        .contentType(MediaType.MULTIPART_FORM_DATA)
                        .body(BodyInserters.fromMultipartData(parts))
                        .retrieve()
                        .bodyToMono(Long.class)
                        .map(idFuente -> {
                            fuenteDTO.setIdExterno(idFuente);
                            return fuenteDTO;
                        })
                )
                .doFinally(signal -> {
                    try {
                        Files.deleteIfExists(Path.of("fuente-" + archivo.getOriginalFilename()));
                    } catch (Exception e) {
                        System.err.println("No se pudo eliminar el archivo temporal: " + e.getMessage());
                    }
                });
    }

    private Mono<FuenteDTO> crearFuenteProxy(FuenteDTO fuenteDTO){
        FuenteProxy input = new FuenteProxy();
        input.setTipoFuente(TipoFuente.METAMAPA);
        input.setUrl(fuenteDTO.getPath());
        input.setApiKey(fuenteDTO.getApiKey()); // cuando la tengas, la agregás acá

        return webClientProxy.post()
                .uri("")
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
        FuenteOutputAgregador body = FuenteOutputAgregador.builder()
                .idFuente(fuenteDTO.getIdExterno())
                .origen(fuenteDTO.getTipoFuente().toUpperCase())
                .path(fuenteDTO.getPath())
                .build();

        return webClientAgregador.post()
                .uri("/fuentes")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(Void.class);
    }
}
