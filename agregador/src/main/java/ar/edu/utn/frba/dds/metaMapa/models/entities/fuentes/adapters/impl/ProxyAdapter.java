package ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.FuenteHechosAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.ProxyColeccionAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;

import java.time.LocalDateTime;
import java.util.List;

public class ProxyAdapter extends FuenteHechosAdapter implements ProxyColeccionAdapter {

    public ProxyAdapter(String baseUrl, String resourcePath, LocalDateTime lastUpdate) {
        super(baseUrl, resourcePath, lastUpdate);
    }

    @Override
    public List<Coleccion> getColecciones() {
        return List.of();
    }

    @Override
    public List<Hecho> getHechosByColeccion(Coleccion coleccion) {
        return List.of();
    }
}

