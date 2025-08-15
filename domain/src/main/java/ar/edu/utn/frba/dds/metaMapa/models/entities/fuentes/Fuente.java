package ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.IFuenteAdapter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Getter
public class Fuente {
    @Setter
    private String descripcion;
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

    public String getURIString() {
        //if(id == null)
          //  throw new InvalidUrlException("No se puede generar el URI");
        return url + id;
    }

//    public boolean apiUrlCorrecto(String url) {
//        //String regex = "\\w+/\\w+/\\w+/";
//        //Pattern pattern = Pattern.compile(regex);
//        //Matcher matcher = pattern.matcher(url);
//        //return matcher.matches();
//    }
    @JsonIgnore
    public List<Hecho> getHechos() {
        List<Hecho> hechos = adapter.getHechos(getURIString(), lastUpdate);
        if(!hechos.isEmpty()) {
            actualizarLastUpdate();
            return hechos;
        }
        return List.of();
    }

    public void actualizarid(Long id){
        this.id = id;
    }

    public void actualizarLastUpdate() {
        lastUpdate = LocalDateTime.now();
    }
}