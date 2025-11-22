package ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos;

import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class ColeccionInputDTO {
    private Long id;
    private String titulo;
    private List<FuenteOutputAgregador> fuentes;
}
