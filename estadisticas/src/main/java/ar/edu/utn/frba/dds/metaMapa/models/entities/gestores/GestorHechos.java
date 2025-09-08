package ar.edu.utn.frba.dds.metaMapa.models.entities.gestores;

import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.interfaces.IAdapterHechos;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class GestorHechos {
    private IAdapterHechos adapterHechos;
}
