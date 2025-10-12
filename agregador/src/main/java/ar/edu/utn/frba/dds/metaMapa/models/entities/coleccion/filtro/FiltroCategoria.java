package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.filtro;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Filtro.Filtro;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;


public class FiltroCategoria extends Filtro {

    public FiltroCategoria(Categoria categoria) {
        this.categoria = categoria;
    }
    private Categoria categoria;

    @Override
    public boolean cumpleFiltro(Hecho hecho) {
        Categoria categoriaHecho = hecho.getCategoria();
        return this.categoria.equals(categoriaHecho);
    }

    @Override
    public String toTextoLegible(){
        return categoria.toString();
    }
}