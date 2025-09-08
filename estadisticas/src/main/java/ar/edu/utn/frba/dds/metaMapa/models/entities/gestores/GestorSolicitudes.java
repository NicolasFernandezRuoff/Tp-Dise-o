package ar.edu.utn.frba.dds.metaMapa.models.entities.gestores;

import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.interfaces.IAdapterSolicitudes;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class GestorSolicitudes {
    private IAdapterSolicitudes adapterSolicitudes;
}
