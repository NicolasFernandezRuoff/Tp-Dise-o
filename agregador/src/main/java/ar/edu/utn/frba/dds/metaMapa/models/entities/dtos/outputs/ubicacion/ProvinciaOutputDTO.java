package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.ubicacion;

import lombok.Data;

@Data
public class ProvinciaOutputDTO {
    private String nombre;
    private Long id;
    private PaisOutputDTO pais;

    public ProvinciaOutputDTO(Long id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }
}
