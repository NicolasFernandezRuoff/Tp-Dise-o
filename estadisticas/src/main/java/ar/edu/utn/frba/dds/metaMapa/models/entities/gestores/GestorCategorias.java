package ar.edu.utn.frba.dds.metaMapa.models.entities.gestores;

import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.interfaces.IAdapterCategorias;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class GestorCategorias {
    private IAdapterCategorias adapterCategorias;


}
