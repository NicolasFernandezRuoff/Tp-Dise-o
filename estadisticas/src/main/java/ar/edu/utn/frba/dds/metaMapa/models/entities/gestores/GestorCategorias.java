package ar.edu.utn.frba.dds.metaMapa.models.entities.gestores;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.impl.HttpAgregadorCategoriasAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.interfaces.IAdapterCategorias;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
public class GestorCategorias implements IGestor {
    private IAdapterCategorias adapterCategorias;
    private List<Categoria> categorias;

    public GestorCategorias() {
        this.categorias = new ArrayList<>();
        this.adapterCategorias = HttpAgregadorCategoriasAdapter.getInstance();
    }

    public void findAll() {
        List<Categoria> categorias = adapterCategorias.getCategorias();
        this.categorias.addAll(categorias);
    }

}
