package ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.ColeccionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.interfaces.IAdapterColecciones;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

public class HttpAgregadorColeccionesAdapter implements IAdapterColecciones {
    private static HttpAgregadorColeccionesAdapter instance;
    private final WebClient webClient;

    private HttpAgregadorColeccionesAdapter() {
        String baseUrl = this.loadBaseUrl(PROPERTIES_FILE);
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    public static synchronized HttpAgregadorColeccionesAdapter getInstance() {
        if (instance == null) {
            instance = new HttpAgregadorColeccionesAdapter();
        }
        return instance;
    }

    @Override
    public List<Coleccion> getColecciones() {
        String PATH_COLECCIONES = "/colecciones";
        return webClient.get()
                .uri(PATH_COLECCIONES)
                .retrieve()
                .bodyToFlux(ColeccionInputDTO.class)
                .map(ColeccionInputDTO::fromEntity)
                .collectList()
                .block();
    }
}
