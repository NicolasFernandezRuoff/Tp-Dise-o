package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos;


import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Coleccion;

public class ColeccionInputDTO {
    private String titulo;
    private Long id;

    public Coleccion fromEntity() {
        return new Coleccion(id, titulo);
    }
}
