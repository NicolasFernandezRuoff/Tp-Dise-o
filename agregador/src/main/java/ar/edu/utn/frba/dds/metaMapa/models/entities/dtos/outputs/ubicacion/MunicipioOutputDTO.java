package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.ubicacion;

import lombok.Data;

@Data
public class MunicipioOutputDTO {
    public String nombre;
    public Long id;
    public ProvinciaOutputDTO provincia;

    public MunicipioOutputDTO(String nombre, Long id) {
        this.nombre = nombre;
        this.id = id;
    }
}
