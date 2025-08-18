package ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.FuenteHechosAdapter;

import java.time.LocalDateTime;

public class EstaticaAdapter extends FuenteHechosAdapter {

    public EstaticaAdapter(String baseUrl, String resourcePath, LocalDateTime lastUpdate) {
        super(baseUrl, resourcePath, lastUpdate);
    }
}
