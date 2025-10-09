package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs;

import lombok.Builder;
import lombok.Data;

@Data
public class MunicipioOutputDTO {
    public String nombre;
    public Long id;

    public MunicipioOutputDTO(String nombre, Long id) {
        this.nombre = nombre;
        this.id = id;
    }
}
