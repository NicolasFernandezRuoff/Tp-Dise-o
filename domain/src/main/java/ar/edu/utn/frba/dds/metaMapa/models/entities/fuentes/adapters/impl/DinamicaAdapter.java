package ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.IFuenteAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;

import java.util.List;

public class DinamicaAdapter implements IFuenteAdapter {
    @Override
    public List<Hecho> getHechos(String URI) {
        return List.of();
    }
}
