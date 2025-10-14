package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos;


import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Fuente;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.stream.Collectors;

@Data
@Builder
public class ColeccionInputDTO {
    private String titulo;
    private Long id;
    private List<FuenteInputDTO> fuentes;

    public Coleccion fromEntity() {
        List<Fuente> fuentes_input = fuentes.stream().map(FuenteInputDTO::fromEntity).toList();
        return new Coleccion(id, titulo, fuentes_input);
    }
}
