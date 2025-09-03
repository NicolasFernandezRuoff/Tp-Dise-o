package ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.FuenteHechosAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name="fuente")
public class Fuente {

    private String url; // "api/dinamicas/fuentes/" // Column (postman)


    @Setter
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long fuent_id; // Incremental (1,1)

    @Enumerated(EnumType.STRING)
    @Column(name="categoria")
    private OrigenHecho tipoFuente; // Column


    @Setter
    @Transient
    private String baseUrl;
    @Setter
    @Transient
    private FuenteHechosAdapter adapter;
    @Transient
    private LocalDateTime lastUpdate =  null; // Column
    @Setter
    @Transient
    private Long id;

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