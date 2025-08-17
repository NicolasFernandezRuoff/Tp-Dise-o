package ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.FuenteAdapter;

import java.time.LocalDateTime;

public class DinamicaAdapter extends FuenteAdapter {

    public DinamicaAdapter(String baseUrl, String resourcePath, LocalDateTime lastUpdate) {
        super(baseUrl, resourcePath, lastUpdate);
    }
}
