package ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.DinamicaSenderAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.FuenteHechosAdapter;

import java.time.LocalDateTime;

public class DinamicaAdapter extends FuenteHechosAdapter implements DinamicaSenderAdapter {
    private final String deletedPath = "/eliminacion";

    public DinamicaAdapter(String baseUrl, String resourcePath, LocalDateTime lastUpdate) {
        super(baseUrl, resourcePath, lastUpdate);
    }

    public Void sendDeletedHecho(Long idHecho) {
        String uri = String.format("%s/hechos/%d%s", resourcePath, idHecho, deletedPath);

        return webClient.post()
                .uri(uri)
                .retrieve()
                .bodyToMono(Void.class) // no esperamos body de respuesta
                .block();
    }

}
