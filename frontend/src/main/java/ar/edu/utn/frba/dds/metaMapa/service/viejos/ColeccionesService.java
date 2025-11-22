package ar.edu.utn.frba.dds.metaMapa.service.viejos;
/*
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionDTO;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.ArrayList;

@Service
public class ColeccionesService {
    // Clase deshabilitada - código comentado
    // Método stub para que compile
    public Flux<ColeccionDTO> obtenerColecciones() {
        return Flux.fromIterable(new ArrayList<>());
    }
}



import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.*;
import ar.edu.utn.frba.dds.metaMapa.service.fixes.IColeccionesService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IFuenteService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IHechoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.*;

@Service
public class ColeccionesService implements IColeccionesService {
    private final WebClient webClient;
    private final IHechoService hechoService;
    private final IFuenteService fuenteService;
    private final ObjectMapper objectMapper;

    public ColeccionesService(
            @Value("${APIAgregacion.api.base-url}") String baseUrl,
            IHechoService hechoService,
            ObjectMapper objectMapper,
            IFuenteService fuenteService ) {
        System.out.println("Base URL: " + baseUrl + "/colecciones");
        this.webClient = WebClient.builder().baseUrl(baseUrl).build();
        this.hechoService = hechoService;
        this.objectMapper = objectMapper;
        this.fuenteService = fuenteService;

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
                .flatMap(this::enriquecerColeccion)
                .map(this::calcularEstadisticas)
                .doOnError(e -> System.err.println("Error al obtener colecciones: " + e.getMessage()));
    }
    
    @Override
    public Mono<ColeccionDTO> obtenerColeccionPorId(Long idColeccion) {
        return obtenerColeccionPorIdConFiltro(idColeccion, new FiltrosAgregadorDTO())
                .map(this::calcularEstadisticas);
    }

    @Override
    public Mono<ColeccionDTO> obtenerColeccionPorIdConFiltro(Long idColeccion, FiltrosAgregadorDTO filtro) {
        return webClient.get()
                .uri("/colecciones/{idColeccion}", idColeccion)
                .retrieve()
                .onStatus(HttpStatusCode::isError, response -> {
                    if (response.statusCode() == HttpStatus.NOT_FOUND) {
                        return Mono.error(new RuntimeException("Endpoint /colecciones/id no encontrado"));
                    }
                    return Mono.error(new RuntimeException("Error al obtener coleccion: " + response.statusCode()));
                })
                .bodyToMono(ColeccionDTO.class)
                .flatMap(coleccion -> enriquecerColeccion(coleccion, idColeccion, filtro))
                .doOnError(e -> System.err.println("Error al obtener colección: " + e.getMessage()));
    }

    private Mono<ColeccionDTO> enriquecerColeccion(ColeccionDTO coleccion) {
        // Crear filtros con modo irrestricto por defecto
        FiltrosAgregadorDTO filtrosDTO = FiltrosAgregadorDTO.builder()
                .modoCurado(false) // Modo irrestricto por defecto
                .build();
        return enriquecerColeccion(coleccion, coleccion.getId(), filtrosDTO);
    }

    private Mono<ColeccionDTO> enriquecerColeccion(ColeccionDTO coleccion, Long idColeccion, FiltrosAgregadorDTO filtro) {
        return hechoService.solicitarHechosPorIdColeccion(idColeccion, filtro)
                .collectList()
                .map(hechos -> procesarColeccionConHechos(coleccion, hechos))
                .defaultIfEmpty(coleccion);
    }

    private ColeccionDTO procesarColeccionConHechos(ColeccionDTO coleccion, List<HechoInputDTO> hechos) {
        coleccion.setHechosPorColeccion(hechos);

        if (hechos != null && !hechos.isEmpty()) {
            // Imagen principal
            coleccion.setImagen(
                    hechos.stream()
                            .filter(h -> h.getMultimedia() != null && !h.getMultimedia().isEmpty())
                            .map(h -> h.getMultimedia().get(0))
                            .findFirst()
                            .orElse(null)
            );


            List<Map<String, String>> ubicacionesSimples = hechos.stream()
                    .map(HechoInputDTO::getUbicacion)
                    .filter(Objects::nonNull)
                    .map(u -> Map.of(
                            "latitud", normalizarCoordenada(u.getLatitud()), // Por si las dudas
                            "longitud", normalizarCoordenada(u.getLongitud()) // Por si las dudas
                    ))
                    .toList();

            try {
                coleccion.setUbicacionesJson(objectMapper.writeValueAsString(ubicacionesSimples));
            } catch (Exception e) {
                coleccion.setUbicacionesJson("[]");
            }
        } else {
            coleccion.setUbicacionesJson("[]");
        }

        return coleccion;
    }

    private String normalizarCoordenada(String valor) {
        if (valor == null || valor.isBlank()) return null;

        // Si ya es un número válido, no lo toques
        if (valor.matches("-?\\d+(\\.\\d+)?")) {
            return valor;
        }

        // Elimina todos los puntos menos el último (por si viniera tipo -36.868.375)
        String fixed = valor.replaceAll("\\.(?=.*\\.)", "");
        try {
            double numero = Double.parseDouble(fixed);
            return String.valueOf(numero);
        } catch (NumberFormatException e) {
            System.err.println("Coordenada inválida: " + valor);
            return null;
        }
    }

    @Override
    public Mono<ColeccionAgregacion> crearColeccion(ColeccionDTO coleccion) {

        ColeccionAgregacion coleccionNueva = this.mapperToAgregacion(coleccion);
        System.out.println(coleccionNueva);


        return webClient.post()
                .uri("/colecciones")
                .bodyValue(coleccionNueva)
                .retrieve()
                .bodyToMono(ColeccionAgregacion.class)
                .doOnError(e -> System.err.println("Error al crear la fuente: " + e.getMessage()));
    }

    @Override
    public Mono<ColeccionDTO> actualizarColeccion(Long id, ColeccionDTO coleccion) {
        ColeccionAgregacion coleccionActualizada = mapperToAgregacion(coleccion);
        
        return webClient.put()
                .uri("/colecciones/{id}", id)
                .bodyValue(coleccionActualizada)
                .retrieve()
                .bodyToMono(ColeccionDTO.class)
                .doOnError(e -> System.err.println("Error al actualizar colección: " + e.getMessage()));
    }
    
    @Override
    public Mono<Void> eliminarColeccion(Long id) {
        return webClient.delete()
                .uri("/colecciones/{id}", id)
                .retrieve()
                .bodyToMono(Void.class)
                .doOnError(e -> System.err.println("Error al eliminar colección: " + e.getMessage()));
    }

    private ColeccionDTO calcularEstadisticas(ColeccionDTO coleccion) {
        if (coleccion.getHechosPorColeccion() != null) {
            coleccion.setCantidadHechos(coleccion.getHechosPorColeccion().size());
        }
        if (coleccion.getFuentes() != null) {
            coleccion.setCantidadFuentes(coleccion.getFuentes().size());
            coleccion.setFuentesIds(coleccion.getFuentes().stream()
                    .map(FuenteOutputAgregador::getIdExterno)
                    .toList());
        }
        if (coleccion.getCriterioDePertenencia() != null) {
            coleccion.setCantidadCriterios(coleccion.getCriterioDePertenencia().size());
        }
        return coleccion;
    }

    private ColeccionAgregacion mapperToAgregacion(ColeccionDTO dto) {
        return ColeccionAgregacion.builder()
                .titulo(dto.getTitulo())
                .descripcion(dto.getDescripcion())
                .algoritmoConsenso(dto.getAlgoritmoConsenso())
                .criterioDePertenencia(dto.getCriterioDePertenencia() != null
                        ? dto.getCriterioDePertenencia().stream()
                        .map(f -> new FiltrosDTO(
                                f.getCategoria(),
                                f.getTitulo(),
                                f.getFechaInicio(),
                                f.getFechaFin(),
                                f.getLatitud(),
                                f.getLongitud()
                        ))
                        .toList()
                        : List.of())
                .fuentes(dto.getFuentes() != null
                        ? dto.getFuentes().stream()
                        .map(f -> FuenteInputAgregador.builder()
                                .idExterno(f.getIdExterno())
                                .tipoFuente(f.getTipoFuente())
                                .path(f.getPath())
                                .build())
                        .toList()
                        : List.of())
                .build();
    }


}
 */
