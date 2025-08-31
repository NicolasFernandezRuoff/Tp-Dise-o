package ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.FuenteHechosAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
public class Fuente {

    private String url; // "api/dinamicas/fuentes/" // Column (postman)
    private OrigenHecho tipoFuente; // Column
    @Setter
    private Long id; // Incremental (1,1)
    @Setter
    private FuenteHechosAdapter adapter;
    private LocalDateTime lastUpdate =  null; // Column

    public Fuente(String url, OrigenHecho tipoFuente) {
        this.url = url;
        this.tipoFuente = tipoFuente;
    }

    public String getURIString() {
        //if(id == null)
          //  throw new InvalidUrlException("No se puede generar el URI");
        return url + id;
    }

    @JsonIgnore
    public List<Hecho> getHechos() {
        List<Hecho> hechos = adapter.getHechos();
        if(!hechos.isEmpty()) {
            actualizarLastUpdate();
            return hechos;
        }
        return List.of();
    }

    public void actualizarLastUpdate() {
        lastUpdate = LocalDateTime.now();
    }

}