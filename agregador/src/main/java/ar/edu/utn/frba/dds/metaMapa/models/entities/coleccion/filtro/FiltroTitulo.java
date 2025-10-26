package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.filtro;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.filtro.Filtro;


public class FiltroTitulo extends Filtro {

    private String titulo;

    public FiltroTitulo(String titulo) {
        this.titulo = titulo;
    }

    @Override
    public boolean cumpleFiltro(Hecho unHecho) {
        return titulo.equals(unHecho.getTitulo());
    }

    @Override
    public String toTextoLegible() {
        return "Criterio Titulo: " + titulo;
    }
}