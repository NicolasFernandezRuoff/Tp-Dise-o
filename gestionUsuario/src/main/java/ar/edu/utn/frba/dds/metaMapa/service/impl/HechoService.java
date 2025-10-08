package ar.edu.utn.frba.dds.metaMapa.service.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dto.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.*;
import ar.edu.utn.frba.dds.metaMapa.service.IHechoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class HechoService implements IHechoService {

    private final WebClient webClient;
    public HechoService(
            @Value("${APIDinamica.api.base-url}") String baseUrl
    ) {
        System.out.println("Base URL: " + baseUrl + "/hechos");
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    @Override
    public Mono<Void> guardarHecho(HechoInputDTO hecho, Flux<FilePart> imagenes) {
        ObjectMapper mapper = new ObjectMapper();
        hecho.setIdContribuyente(1L); // Temporal

        inicializarObjetosAnidados(hecho);

        return Mono.fromCallable(() -> mapper.writeValueAsString(hecho))
                .flatMapMany(hechoJson -> {
                    MultipartBodyBuilder builder = new MultipartBodyBuilder();
                    builder.part("hecho", hechoJson)
                            .contentType(MediaType.APPLICATION_JSON);

                    if (imagenes != null) {
                        return imagenes
                                .flatMap(filePart ->
                                        filePart.content()
                                                .map(dataBuffer -> dataBuffer.readableByteCount())
                                                .reduce(Integer::sum)
                                                .thenReturn(filePart) // devuelve el FilePart para seguir construyendo el multipart
                                )
                                .collectList()
                                .map(lista -> {
                                    // Agregamos cada FilePart al builder sin imprimir nada
                                    lista.forEach(fp -> builder.part("file", fp)
                                            .contentType(fp.headers().getContentType()));
                                    return builder.build();
                                });
                    } else {
                        return Mono.just(builder.build());
                    }
                })
                .flatMap(parts ->
                        webClient.post()
                                .uri("/1/hechos")
                                .contentType(MediaType.MULTIPART_FORM_DATA)
                                .body(BodyInserters.fromMultipartData(parts))
                                .retrieve()
                                .bodyToMono(HechoInputDTO.class)
                                .doOnError(err -> System.err.println("Error al crear hecho: " + err.getMessage()))
                                .then()
                ).then();
    }

    // ya que Sprinboot no sabe incializar las ubicaciones solo paraz no romper todo
    private void inicializarObjetosAnidados(HechoInputDTO hecho) {
        if (hecho.getUbicacion() == null) hecho.setUbicacion(new UbicacionDTO());
        UbicacionDTO ubicacion = hecho.getUbicacion();

        if (ubicacion.getLocalidad() == null) ubicacion.setLocalidad(new LocalidadDTO());
        LocalidadDTO localidad = ubicacion.getLocalidad();

        if (localidad.getMunicipio() == null) localidad.setMunicipio(new MunicipioDTO());
        MunicipioDTO municipio = localidad.getMunicipio();

        if (municipio.getProvincia() == null) municipio.setProvincia(new ProvinciaDTO());
        ProvinciaDTO provincia = municipio.getProvincia();

        if (provincia.getPais() == null) provincia.setPais(new PaisDTO());
    }

}
