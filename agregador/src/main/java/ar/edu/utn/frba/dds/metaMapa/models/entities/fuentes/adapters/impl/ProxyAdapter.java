package ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.IFuenteAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.IProxyColeccionAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.util.List;
// Segregación de interfaces
public class ProxyAdapter implements IFuenteAdapter, IProxyColeccionAdapter {
    private final WebClient webClient;

    public ProxyAdapter() {
        this.webClient = WebClient.create("http://localhost:8081");
    }

    @Override
    public List<Hecho> getHechos(String URI, LocalDateTime lastUpdate) {
        try {
            return webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path(URI + "/hechos")
                            .queryParam("lastUpdate", lastUpdate)
                            .build())
                    .retrieve()
                    .bodyToFlux(HechoDTO.class)
                    .map(hechoDTO -> Hecho.builder()
                            .idFuente(hechoDTO.getIdFuente())
                            .titulo(hechoDTO.getTitulo())
                            .descripcion(hechoDTO.getDescripcion())
                            .categoria(hechoDTO.getCategoria())
                            .ubicacion(hechoDTO.getUbicacion())
                            .fechaAcontecimiento(hechoDTO.getFechaAcontecimiento())
                            .fechaAlta(hechoDTO.getFechaAlta())
                            .etiquetas(hechoDTO.getEtiquetas())
                            .origen(hechoDTO.getOrigen())
                            .multimedia(hechoDTO.getMultimedia())
                            .id(hechoDTO.getIdHecho())
                            .build())
                    .collectList()
                    .block(); // ToDo: preguntar --> el problema es que el adapter está en dominio, por ende, hacerlo Mono hace que se contagien todas las entidades, pero si está en block, no es reactivo
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener los hechos de la API", e);
        }
    }

    @Override
    public List<Coleccion> getColecciones() {
        return List.of();
    }
}
