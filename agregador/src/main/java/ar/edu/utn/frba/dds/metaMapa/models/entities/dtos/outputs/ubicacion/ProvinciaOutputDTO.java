package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.ubicacion;

import lombok.Data;

@Data
public class ProvinciaOutputDTO {
    private String nombre;
    private Long id;
    private Long pais_id;

    public ProvinciaOutputDTO(String nombre, Long id, Long pais_id) {
        this.nombre = nombre;
        this.id = id;
        this.pais_id = pais_id;
    }

    public ProvinciaOutputDTO(Long id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }
}
