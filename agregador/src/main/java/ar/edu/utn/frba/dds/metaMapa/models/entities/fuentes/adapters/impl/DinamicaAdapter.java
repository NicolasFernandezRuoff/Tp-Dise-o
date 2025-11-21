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
        // resourcePath ya incluye el idFuente, ej: "/1" o "/1/hechos"
        // Necesitamos construir: baseUrl + resourcePath + /hechos/{idHecho}/eliminacion
        String uri = String.format("%s%s/hechos/%d%s", baseUrl, resourcePath, idHecho, deletedPath);
        System.out.println("Enviando eliminación de hecho a dinámica: " + uri);

        return webClient.patch()
                .uri(uri)
                .retrieve()
                .bodyToMono(Void.class)
                .timeout(DINAMICA_TIMEOUT)
                .doOnSuccess(v -> System.out.println(" Hecho eliminado exitosamente en dinámica: ID=" + idHecho))
                .doOnError(e -> {
                    System.err.println(" Error al enviar eliminación a dinámica: " + e.getMessage());
                    e.printStackTrace();
                })
                .block(DINAMICA_TIMEOUT);
    }

    public static DinamicaAdapter getInstance() {
        return instance;
    }

}
