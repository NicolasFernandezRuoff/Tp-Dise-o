package ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.FuenteHechosAdapter;

public class EstaticaAdapter extends FuenteHechosAdapter {
    private static final EstaticaAdapter instance = new EstaticaAdapter();

    private EstaticaAdapter() {}
    public static EstaticaAdapter getInstance() {
        return instance;
    }
}
