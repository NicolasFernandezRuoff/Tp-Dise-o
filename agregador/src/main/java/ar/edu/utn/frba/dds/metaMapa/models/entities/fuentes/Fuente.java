package ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.FuenteHechosAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.converters.AdapterConverter;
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
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="id_fuente_externa")
    private Long idFuenteExterna;

    @Column(name="resource_path")
    private String url; // blablabla/api/dinamicas/

    @Enumerated(EnumType.STRING)
    @Column(name="tipoFuente")
    private OrigenHecho tipoFuente; // Column

    @Column(name="baseUrl")
    private String baseUrl; // http:blablabla

    @Column(name="adapter")
    @Convert(converter = AdapterConverter.class)
    private FuenteHechosAdapter adapter; // ToDo

    @Column(name="ultima_actualizacion")
    private LocalDateTime lastUpdate = null; // Column

    public Fuente(String url, OrigenHecho tipoFuente) {
        this.url = url;
        this.tipoFuente = tipoFuente;
    }

    public String getFullURI() {
        return url + "/" + idFuenteExterna;
    }

    @JsonIgnore
    public List<HechoInputDTO> getHechos() {
        List<HechoInputDTO> hechos = this.adapter.getHechos(baseUrl, this.getFullURI(), lastUpdate);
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