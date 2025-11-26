package ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Solicitud;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.SolicitudInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.interfaces.IAdapterSolicitudes;
import org.springframework.web.reactive.function.client.WebClient;
import java.util.List;

public class HttpAgregadorSolicitudesAdapter implements IAdapterSolicitudes {
    private static HttpAgregadorSolicitudesAdapter instance;
    private final WebClient webClient;

    private HttpAgregadorSolicitudesAdapter() {
        String baseUrl = this.loadBaseUrl(PROPERTY);
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .codecs(configurer -> configurer
                        .defaultCodecs()
                        // AUMENTAR LÍMITE: De 256KB a 16MB (o lo que necesites)
                        .maxInMemorySize(16 * 1024 * 1024))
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
        System.out.println("=== [HttpAgregadorSolicitudesAdapter] Obteniendo solicitudes desde agregador ===");
        System.out.println("[HttpAgregadorSolicitudesAdapter] PATH: " + PATH_SOLICITUDES);
        return webClient.get()
                .uri(PATH_SOLICITUDES)
                .retrieve()
                .bodyToFlux(SolicitudInputDTO.class)
                .doOnNext(dto -> {
                    System.out.println("[HttpAgregadorSolicitudesAdapter] DTO recibido: ID=" + dto.getId() + 
                                     ", ID Hecho=" + dto.getIdHecho() + 
                                     ", estadoReciente=" + (dto.getEstadoReciente() != null ? 
                                         "presente (estado=" + dto.getEstadoReciente().getEstado() + ")" : "null"));
                })
                .map(dto -> {
                    Solicitud solicitud = dto.fromEntity();
                    System.out.println("[HttpAgregadorSolicitudesAdapter] Solicitud mapeada: ID=" + solicitud.getId() + 
                                     ", Estado=" + solicitud.getEstadoSolicitud());
                    return solicitud;
                })
                .collectList()
                .block();
    }
}
