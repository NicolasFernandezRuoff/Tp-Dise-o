package ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters;

import reactor.core.publisher.Mono;

public interface IDinamicaAdapter {
    Void sendDeletedHecho(String baseUrl, String resourcePath, Long idHecho);
}
