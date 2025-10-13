package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.ubicacion;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class LocalidadOutputDTO {
    private String nombre;
    private Long id;
    private Long municipio_id;

    public LocalidadOutputDTO(String nombre, Long id, Long municipio_id) {
        this.nombre = nombre;
        this.municipio_id = municipio_id;
        this.id = id;
    }

    public LocalidadOutputDTO(String nombre, Long id) {
        this.nombre = nombre;
        this.id = id;
    }
}
