package ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Solicitud;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.interfaces.IAdapterSolicitudes;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Properties;

public class HttpAgregadorSolicitudesAdapter implements IAdapterSolicitudes {
    private static HttpAgregadorSolicitudesAdapter instance;
    private final WebClient webClient;

    private HttpAgregadorSolicitudesAdapter() {
        String baseUrl = this.loadBaseUrl(PROPERTIES_FILE);
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    public static synchronized HttpAgregadorSolicitudesAdapter getInstance() {
        if (instance == null) {
            instance = new HttpAgregadorSolicitudesAdapter();
        }
        return instance;
    }

    @Override
    public List<Solicitud> getSolicitudes() {
        String PATH_SOLICITUDES = "/solicitudes";
        return webClient.get()
                .uri(PATH_SOLICITUDES)
                .retrieve()
                .bodyToFlux(Solicitud.class)
                .collectList()
                .block();
    }
}
