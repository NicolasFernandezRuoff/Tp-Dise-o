package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.ubicacion;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class LocalidadOutputDTO {
    private String nombre;
    private Long id;
    private MunicipioOutputDTO municipio;

    public LocalidadOutputDTO(String nombre, Long id, MunicipioOutputDTO municipio) {
        this.nombre = nombre;
        this.municipio = municipio;
        this.id = id;
    }

    public LocalidadOutputDTO(String nombre, Long id) {
        this.nombre = nombre;
        this.id = id;
    }
}
