package ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoDTO;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.util.List;

public abstract class FuenteAdapter {
    protected WebClient webClient;
    protected String resourcePath;
    protected LocalDateTime lastUpdate;

    protected FuenteAdapter(String baseUrl, String resourcePath, LocalDateTime lastUpdate) {
        this.webClient = WebClient.builder().baseUrl(baseUrl).build();
        this.resourcePath = resourcePath;
        this.lastUpdate = lastUpdate;
    }

    public List<Hecho> getHechos() {
        try {
            return webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path(resourcePath + "/hechos")
                            .queryParam("lastUpdate", lastUpdate)
                            .build())
                    .retrieve()
                    .bodyToFlux(HechoDTO.class)
                    .map(this::toDomain)
                    .collectList()
                    .block();
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener los hechos de la API", e);
        }
    }

    public Hecho toDomain(HechoDTO hechoDTO) {
        return Hecho.builder()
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
                .build();
    }
}
