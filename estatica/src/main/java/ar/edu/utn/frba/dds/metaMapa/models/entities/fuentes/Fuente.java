package ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.IFuenteAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
public class Fuente {
    @Setter
    private String descripcion;
    @Getter
    private String url; // "api/dinamicas/fuentes/"
    private OrigenHecho tipoFuente;
    @Setter
    private Long id;
    @Setter
    private IFuenteAdapter adapter;
    private LocalDateTime lastUpdate =  null;

    public Fuente(String url, OrigenHecho tipoFuente) {
        this.url = url;
        this.tipoFuente = tipoFuente;
    }

}