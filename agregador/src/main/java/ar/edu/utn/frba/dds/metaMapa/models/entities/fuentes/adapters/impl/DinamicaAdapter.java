package ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.FuenteHechosAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.IDinamicaAdapter;

import java.time.Duration;

public class DinamicaAdapter extends FuenteHechosAdapter implements IDinamicaAdapter {
    private final String deletedPath = "/eliminacion";
    private static final DinamicaAdapter instance = new DinamicaAdapter();
    private static final Duration DINAMICA_TIMEOUT = Duration.ofSeconds(10);

    private DinamicaAdapter() {}

    @Override
    public Void sendDeletedHecho(String baseUrl, String resourcePath, Long idHecho) {
        String uri = String.format("%s%s/hechos/%d%s", baseUrl, resourcePath, idHecho, deletedPath);
        System.out.println("Enviando a: " + uri);

        return webClient.patch()
                .uri(uri)
                .retrieve()
                .bodyToMono(Void.class)
                .timeout(DINAMICA_TIMEOUT)
                .doOnError(e -> System.err.println("Error al enviar eliminación: " + e.getMessage()))
                .block(DINAMICA_TIMEOUT);
    }

    public static DinamicaAdapter getInstance() {
        return instance;
    }

}
