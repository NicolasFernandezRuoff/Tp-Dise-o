package ar.edu.utn.frba.dds.metaMapa.models.entities.gestores;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.impl.HttpAgregadorCategoriasAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.interfaces.IAdapterCategorias;
import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Setter
@Getter
public class GestorCategorias implements IGestor<Categoria> {
    private IAdapterCategorias adapterCategorias;

    public GestorCategorias() {
        this.adapterCategorias = HttpAgregadorCategoriasAdapter.getInstance();
    }

    public List<Categoria> solicitar() {
        return adapterCategorias.getCategorias();
    }

}
