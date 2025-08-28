package ar.edu.utn.frba.dds.metaMapa.models.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.consenso.AlgoritmoConsenso;
import ar.edu.utn.frba.dds.metaMapa.models.fuente.Fuente;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class Coleccion {

    private final String titulo;
    private String descripcion;
    // private final Administrador administrador;
    @Getter
    private List<Fuente> fuentes;
    private AlgoritmoConsenso algoritmoConsenso;
    private String id;

    public Coleccion(String titulo,
                     AlgoritmoConsenso algoritmoConsenso){
        this.titulo = titulo;
        this.fuentes = new ArrayList<>();
        this.algoritmoConsenso = algoritmoConsenso;
    }


}