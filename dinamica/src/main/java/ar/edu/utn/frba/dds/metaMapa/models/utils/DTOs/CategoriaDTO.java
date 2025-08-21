package ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CategoriaDTO {
    private String descripcion;

    public CategoriaDTO(String descripcion) {
        this.descripcion = descripcion;
    }
}