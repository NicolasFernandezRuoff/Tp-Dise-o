package ar.edu.utn.frba.dds.metaMapa.service.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dto.FiltrosDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.SolicitudDeModificacionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.*;
import ar.edu.utn.frba.dds.metaMapa.service.IHechoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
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
    public Mono<Void> guardarHecho(HechoInputDTO hecho, Flux<FilePart> imagenes) {
        ObjectMapper mapper = new ObjectMapper();
        hecho.setIdContribuyente(1L); // Temporal

        System.out.println("Hechooo" + hecho);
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
                        webClientDinamica.post()
                                .uri("/1/hechos")
                                .contentType(MediaType.MULTIPART_FORM_DATA)
                                .body(BodyInserters.fromMultipartData(parts))
                                .retrieve()
                                .bodyToMono(HechoInputDTO.class)
                                .doOnError(err -> System.err.println("Error al crear hecho: " + err.getMessage()))
                                .then()
                ).then();
    }
    // TODO creo qeu ya se puede sacar esto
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
}
