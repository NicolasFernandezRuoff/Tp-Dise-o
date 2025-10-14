package ar.edu.utn.frba.dds.metaMapa.models.entities.gestores;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Solicitud;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.impl.HttpAgregadorSolicitudesAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.interfaces.IAdapterSolicitudes;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
public class GestorSolicitudes implements IGestor<Solicitud> {
    private IAdapterSolicitudes adapterSolicitudes;

    public GestorSolicitudes() {
        this.adapterSolicitudes = HttpAgregadorSolicitudesAdapter.getInstance();
    }

    public List<Solicitud> solicitar() {
        return this.adapterSolicitudes.getSolicitudes();
    }
}
