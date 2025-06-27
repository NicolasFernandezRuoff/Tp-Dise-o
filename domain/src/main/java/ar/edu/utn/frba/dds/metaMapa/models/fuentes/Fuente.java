package ar.edu.utn.frba.dds.metaMapa.models.fuentes;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.models.fuentes.adapters.IFuenteAdapter;
import lombok.Setter;

public class Fuente {
    @Setter
    private String descripcion;
    private String url; // "api/dinamicas/fuentes/"
    private OrigenHecho tipoFuente;
    @Setter
    private Long id; // En el repo
    private IFuenteAdapter adapter;

    public Fuente(String url, OrigenHecho tipoFuente) {
        this.url = url;
        this.tipoFuente = tipoFuente;
    }

    public String getURI() {
        return url + id;
    }

}