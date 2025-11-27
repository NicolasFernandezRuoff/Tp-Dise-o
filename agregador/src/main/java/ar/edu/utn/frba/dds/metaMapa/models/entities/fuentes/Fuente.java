package ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.adapters.FuenteHechosAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.converters.AdapterConverter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import reactor.core.publisher.Flux;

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
    private FuenteHechosAdapter adapter;

    @Column(name="ultima_actualizacion")
    private LocalDateTime lastUpdate = LocalDateTime.of(2020, 1, 1, 0, 0); // Column

    public Fuente(String url, OrigenHecho tipoFuente) {
        this.url = url;
        this.tipoFuente = tipoFuente;
    }

    public String getFullURI() {
        return url + "/" + idFuenteExterna;
    }

    @JsonIgnore
    public Flux<HechoInputDTO> getHechosReactive() {
        if (this.adapter == null) {
            return Flux.empty();
        }
        return this.adapter.getHechosReactive(this.baseUrl, this.getFullURI(), this.lastUpdate)
                .doOnNext(h -> {/* opcional log por hecho */ })
                .doOnComplete(this::actualizarLastUpdate);
    }

    public void actualizarLastUpdate() {
        lastUpdate = LocalDateTime.now();
    }

}