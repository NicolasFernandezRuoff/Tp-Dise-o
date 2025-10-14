package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.ubicacion;

import lombok.Data;

@Data
public class MunicipioOutputDTO {
    public String nombre;
    public Long id;
    public Long provincia_id;

    public MunicipioOutputDTO(String nombre, Long id) {
        this.nombre = nombre;
        this.id = id;
    }

    public MunicipioOutputDTO(String nombre, Long id, Long provincia_id) {
        this.nombre = nombre;
        this.id = id;
        this.provincia_id = provincia_id;
    }
}
