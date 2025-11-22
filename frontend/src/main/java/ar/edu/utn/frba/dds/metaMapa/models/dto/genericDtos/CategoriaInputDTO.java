package ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class CategoriaInputDTO {
    private String nombre;
    private Long id;
}
