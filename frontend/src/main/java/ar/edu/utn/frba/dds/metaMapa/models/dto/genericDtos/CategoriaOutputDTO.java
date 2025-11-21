package ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoriaOutputDTO {
    private String categoria;
    private Long id;
}
