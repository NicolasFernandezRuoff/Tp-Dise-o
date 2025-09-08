package ar.edu.utn.frba.dds.metaMapa.models.entities.gestores;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.interfaces.IAdapterCategorias;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class GestorCategorias {
    private IAdapterCategorias adapterCategorias;

    public GestorCategorias(IAdapterCategorias adapterCategorias) {
        this.adapterCategorias = adapterCategorias;
    }

    public List<Categoria> getCategorias() {
        return adapterCategorias.getCategorias();
    }

}
