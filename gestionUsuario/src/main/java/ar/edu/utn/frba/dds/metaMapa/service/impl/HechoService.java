package ar.edu.utn.frba.dds.metaMapa.service.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dto.FiltrosDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.SolicitudDeModificacionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.*;
import ar.edu.utn.frba.dds.metaMapa.service.IHechoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;

@Service
public class HechoService implements IHechoService {

    private final WebClient webClientDinamica;
    private final WebClient webClientAgregador;


    public HechoService(
            @Value("${APIDinamica.api.base-url}") String baseUrldinamica,
            @Value("${APIAgregacion.api.base-url}") String baseUrlAgregador) {
        System.out.println("Base URL: " + baseUrldinamica + "/hechos");
        this.webClientDinamica = WebClient.builder().baseUrl(baseUrldinamica).build();
        this.webClientAgregador = WebClient.builder().baseUrl(baseUrlAgregador).build();
    }

    @Override
    public Mono<Void> guardarHecho(HechoInputDTO hecho, List<MultipartFile> imagenes, Long idUsuario) {
        ObjectMapper mapper = new ObjectMapper();

        hecho.setIdContribuyente(idUsuario);


        return Mono.fromCallable(() -> mapper.writeValueAsString(hecho))
                .flatMap(hechoJson -> {
                    MultipartBodyBuilder builder = new MultipartBodyBuilder();
                    builder.part("hecho", hechoJson).contentType(MediaType.APPLICATION_JSON);

                    if (imagenes != null && !imagenes.isEmpty()) {
                        imagenes.forEach(file -> {
                            try {
                                // Copiar archivo temporal a un path seguro
                                Path tempFile = Files.createTempFile("upload-", file.getOriginalFilename());
                                Files.copy(file.getInputStream(), tempFile, StandardCopyOption.REPLACE_EXISTING);

                                builder.part("file", new FileSystemResource(tempFile.toFile()))
                                        .filename(file.getOriginalFilename())
                                        .contentType(MediaType.parseMediaType(file.getContentType()));
                            } catch (IOException e) {
                                throw new RuntimeException("Error copiando archivo temporal: " + e.getMessage(), e);
                            }
                        });
                    }

                    return Mono.just(builder.build());
                })
                .flatMap(parts -> webClientDinamica.post()
                        .uri("/1/hechos")
                        .contentType(MediaType.MULTIPART_FORM_DATA)
                        .body(BodyInserters.fromMultipartData(parts))
                        .retrieve()
                        .bodyToMono(Void.class)
                        .doOnError(err -> System.err.println("Error al crear hecho: " + err.getMessage()))
                )
                .then();
    }




    @Override
    public Flux<HechoInputDTO> solicitarHechosPorIdColeccion(Long idColeccion, FiltrosDTO filtrosDTO) {
        return webClientAgregador.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/navegacion/colecciones/{idColeccion}/hechos/irrestrictos")
                        .queryParamIfPresent("categoria", Optional.ofNullable(filtrosDTO.getCategoria()))
                        .queryParamIfPresent("titulo", Optional.ofNullable(filtrosDTO.getTitulo()))
                        .queryParamIfPresent("fechaInicio", Optional.ofNullable(filtrosDTO.getFechaInicio()))
                        .queryParamIfPresent("fechaFin", Optional.ofNullable(filtrosDTO.getFechaFin()))
                        .queryParamIfPresent("latitud", Optional.ofNullable(filtrosDTO.getLatitud()))
                        .queryParamIfPresent("longitud", Optional.ofNullable(filtrosDTO.getLongitud()))
                        .build(idColeccion)
                )
                .retrieve()
                .bodyToFlux(HechoInputDTO.class)
                .doOnError(e -> System.err.println("Error al solicitar hechos: " + e.getMessage()));
    }

    @Override
    public Mono<HechoInputDTO> conseguirHechoPorColeccion(Long idHecho) {
        return webClientAgregador.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/navegacion/hechos/{idHecho}")
                        .build(idHecho)
                )
                .retrieve()
                .bodyToMono(HechoInputDTO.class)
                .doOnError(e -> System.err.println("Error al solicitar hecho: " + e.getMessage()));
    }

}
