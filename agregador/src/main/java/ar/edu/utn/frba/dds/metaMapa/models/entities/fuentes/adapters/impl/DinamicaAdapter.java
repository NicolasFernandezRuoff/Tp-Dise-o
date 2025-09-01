package ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.DinamicaSenderAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.FuenteHechosAdapter;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

public class DinamicaAdapter extends FuenteHechosAdapter implements DinamicaSenderAdapter {
    private final String deletedPath = "/eliminacion";

    public DinamicaAdapter(String baseUrl, String resourcePath) {
        super(baseUrl, resourcePath);
    }
// "{idFuente}/hechos/{idHecho}/eliminacion"
    public Mono<Void> sendDeletedHecho(Long idHecho) {
        String uri = String.format("%s/hechos/%d%s", resourcePath, idHecho, deletedPath);
        System.out.println(uri);

        return webClient.patch()
                .uri(uri)
                .retrieve()
                .bodyToMono(Void.class); // ✅ Retorna Mono<Void> sin block
    }

}
