package ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CategoriaDTO {
    private String categoria;

    public CategoriaDTO(String categoria) {
        this.categoria = categoria;
    }
}