package ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;

import java.time.LocalDateTime;
import java.util.List;

public interface IFuenteAdapter {
    List<Hecho> getHechos(String URI, LocalDateTime lastUpdate);
}
