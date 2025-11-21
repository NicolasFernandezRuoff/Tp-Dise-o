package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Fuente;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.stream.Collectors;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ColeccionOutputDTO {
    private Long id;
    private String titulo;
    private String descripcion;
    private String algoritmoConsenso;
    private List<FuenteOutputDTO> fuentes;
    private String criterioDePertenencia;

    public Coleccion toEntity() {
        List<Fuente> fuentes_entity = fuentes != null 
            ? fuentes.stream().map(FuenteOutputDTO::toEntity).collect(Collectors.toList())
            : List.of();
        return new Coleccion(id, titulo, fuentes_entity);
    }
}

