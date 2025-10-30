package ar.edu.utn.frba.dds.metaMapa.service.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dto.FiltrosAgregadorDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.service.IHechoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Service;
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
    public Flux<HechoInputDTO> solicitarHechosPorIdColeccion(Long idColeccion, FiltrosAgregadorDTO filtrosDTO) {
        String modoPath = filtrosDTO.getModoCurado() ? "curados" : "irrestrictos";
        
        return webClientAgregador.get()
                .uri(uriBuilder -> {
                    var builder = uriBuilder
                            .path("/navegacion/colecciones/{idColeccion}/hechos/" + modoPath);

                    Optional.ofNullable(filtrosDTO.getCategorias())
                            .filter(list -> !list.isEmpty())
                            .ifPresent(list -> list.forEach(c -> builder.queryParam("categorias", c)));

                    Optional.ofNullable(filtrosDTO.getTitulos())
                            .filter(list -> !list.isEmpty())
                            .ifPresent(list -> list.forEach(t -> builder.queryParam("titulos", t)));

                    Optional.ofNullable(filtrosDTO.getProvincias())
                            .filter(list -> !list.isEmpty())
                            .ifPresent(list -> list.forEach(p -> builder.queryParam("provincias", p)));

                    Optional.ofNullable(filtrosDTO.getMunicipios())
                            .filter(list -> !list.isEmpty())
                            .ifPresent(list -> list.forEach(m -> builder.queryParam("municipios", m)));

                    Optional.ofNullable(filtrosDTO.getLocalidades())
                            .filter(list -> !list.isEmpty())
                            .ifPresent(list -> list.forEach(l -> builder.queryParam("localidades", l)));

                    Optional.ofNullable(filtrosDTO.getFuentes())
                            .filter(list -> !list.isEmpty())
                            .ifPresent(list -> list.forEach(f -> builder.queryParam("fuentes", f)));

                    filtrosDTO.getFechaInicio().filter(f -> !f.isBlank())
                            .ifPresent(fi -> builder.queryParam("fechaInicio", fi));
                    filtrosDTO.getFechaFin().filter(f -> !f.isBlank())
                            .ifPresent(ff -> builder.queryParam("fechaFin", ff));

                    return builder.build(idColeccion);
                })
                .retrieve()
                .bodyToFlux(HechoInputDTO.class)
                .doOnError(e -> System.err.println("Error al solicitar hechos (" + modoPath + "): " + e.getMessage()));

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

    @Override
    public Flux<HechoOutputDTO> obtenerHechosPorContribuyente(Long idContribuyente) {
        return webClientDinamica.get()
                .uri("/1/hechos")
                .retrieve()
                .bodyToFlux(HechoOutputDTO.class)
                .filter(hecho -> hecho.getIdContribuyente() != null && 
                                hecho.getIdContribuyente().equals(idContribuyente))
                .doOnError(e -> System.err.println("Error al obtener hechos del contribuyente: " + e.getMessage()));
    }

    @Override
    public Mono<HechoOutputDTO> obtenerHechoPorId(Long idHecho) {
        return webClientDinamica.get()
                .uri("/1/hechos/{idHecho}", idHecho)
                .retrieve()
                .bodyToMono(HechoOutputDTO.class)
                .doOnError(e -> System.err.println("Error al obtener hecho por ID: " + e.getMessage()));
    }

    @Override
    public Mono<Void> actualizarHecho(Long idHecho, HechoInputDTO hechoActualizado, List<MultipartFile> imagenes) {
        ObjectMapper mapper = new ObjectMapper();

        return Mono.fromCallable(() -> mapper.writeValueAsString(hechoActualizado))
                .flatMap(hechoJson -> {
                    MultipartBodyBuilder builder = new MultipartBodyBuilder();
                    builder.part("hecho", hechoJson).contentType(MediaType.APPLICATION_JSON);

                    if (imagenes != null && !imagenes.isEmpty()) {
                        imagenes.forEach(file -> {
                            try {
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
                .flatMap(parts -> webClientDinamica.put()
                        .uri("/1/hechos/{idHecho}", idHecho)
                        .contentType(MediaType.MULTIPART_FORM_DATA)
                        .body(BodyInserters.fromMultipartData(parts))
                        .retrieve()
                        .bodyToMono(Void.class)
                        .doOnError(err -> System.err.println("Error al actualizar hecho: " + err.getMessage()))
                )
                .then();
    }

}
