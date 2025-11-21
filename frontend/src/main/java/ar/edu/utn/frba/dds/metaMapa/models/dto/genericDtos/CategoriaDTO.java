package ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class CategoriaDTO {
    private String categoria;
    private Long id;
}