package ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Hecho;

import java.util.List;

public interface IAdapterHechos extends BasicAdapterInterface {
    List<Hecho> getHechos();
}
