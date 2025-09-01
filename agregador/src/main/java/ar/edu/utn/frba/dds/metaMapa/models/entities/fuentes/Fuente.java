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
    private String baseUrl;
    @Setter
    private FuenteHechosAdapter adapter;
    private LocalDateTime lastUpdate =  null; // Column

    public Fuente(String url, OrigenHecho tipoFuente) {
        this.url = url;
        this.tipoFuente = tipoFuente;
    }

    public String getURIString() {
        return url + id;
    }

    @JsonIgnore
    public List<Hecho> getHechos() {
        List<Hecho> hechos = this.adapter.getHechos(lastUpdate);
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