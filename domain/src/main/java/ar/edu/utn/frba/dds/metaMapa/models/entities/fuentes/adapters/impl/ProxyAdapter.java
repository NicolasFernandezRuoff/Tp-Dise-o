package ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.IFuenteAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.IProxyColeccionAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;

import java.util.List;
// Segregación de interfaces
public class ProxyAdapter implements IFuenteAdapter, IProxyColeccionAdapter {
    @Override
    public List<Hecho> getHechos(String URI) {
        return List.of();
    }

    @Override
    public List<Coleccion> getColecciones() {
        return List.of();
    }
}
