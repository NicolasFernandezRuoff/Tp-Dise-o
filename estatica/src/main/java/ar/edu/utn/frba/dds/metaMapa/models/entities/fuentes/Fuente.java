package ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.IFuenteAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import lombok.Getter;

@Getter
public class Fuente {
    private String path;
    private OrigenHecho tipoFuente;

    public Fuente(String path, OrigenHecho tipoFuente) {
        this.path = path;
        this.tipoFuente = tipoFuente;
    }

}