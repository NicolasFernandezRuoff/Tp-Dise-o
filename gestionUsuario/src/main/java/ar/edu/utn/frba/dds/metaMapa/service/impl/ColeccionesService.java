package ar.edu.utn.frba.dds.metaMapa.service.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dto.ColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.FiltrosDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.UbicacionDTO;
import ar.edu.utn.frba.dds.metaMapa.service.IColeccionesService;
import ar.edu.utn.frba.dds.metaMapa.service.IHechoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.*;

@Service
public class ColeccionesService implements IColeccionesService {
    private final WebClient webClient;
    private final IHechoService hechoService;

    public ColeccionesService(
            @Value("${APIAgregacion.api.base-url}") String baseUrl,
            IHechoService hechoService
    ) {
        System.out.println("Base URL: " + baseUrl + "/colecciones");
        this.webClient = WebClient.builder().baseUrl(baseUrl).build();
        this.hechoService = hechoService;
    }

    @Override
    public Flux<ColeccionDTO> obtenerColecciones() {
        return webClient.get()
                .uri("/colecciones")
                .retrieve()
                .onStatus(HttpStatusCode::isError, response -> {
                    if (response.statusCode() == HttpStatus.NOT_FOUND) {
                        return Mono.error(new RuntimeException("Endpoint /colecciones no encontrado"));
                    }
                    return Mono.error(new RuntimeException("Error al obtener colecciones: " + response.statusCode()));
                })
                .bodyToFlux(ColeccionDTO.class)
                .flatMap(coleccion -> {
                    Long idColeccion = coleccion.getId();
                    FiltrosDTO filtro = new FiltrosDTO();
                    return hechoService.solicitarHechosPorIdColeccion(idColeccion, filtro)
                            .collectList()
                            .map(hechos -> {
                                coleccion.setHechosPorColeccion(hechos);



                                if (hechos != null && !hechos.isEmpty()) {
                                    coleccion.setImagen(
                                            hechos.stream()
                                                    .filter(h -> h.getMultimedia() != null && !h.getMultimedia().isEmpty())
                                                    .map(h -> h.getMultimedia().get(0))
                                                    .findFirst()
                                                    .orElse(null)
                                    );
                                }
                                if (hechos != null && !hechos.isEmpty()) {


                                    List<Map<String, String>> ubicacionesSimples = hechos.stream()
                                            .map(HechoInputDTO::getUbicacion)
                                            .filter(Objects::nonNull)
                                            .map(u -> {
                                                Map<String, String> diccionario = new HashMap<>();
                                                diccionario.put("latitud", u.getLatitud());
                                                diccionario.put("longitud", u.getLongitud());
                                                return diccionario;
                                            })
                                            .toList();

                                    try {
                                        String json = new ObjectMapper().writeValueAsString(ubicacionesSimples);
                                        coleccion.setUbicacionesJson(json);
                                    } catch (Exception e) {
                                        coleccion.setUbicacionesJson("[]");
                                    }

                                } else {
                                    coleccion.setUbicacionesJson("[]");
                                }

                                return coleccion;
                            })
                            .defaultIfEmpty(coleccion);
                })
                .doOnError(e -> System.err.println("Error al obtener colecciones: " + e.getMessage()));
    }
}