package ar.edu.utn.frba.dds.metaMapa.models.entities.gestores;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Solicitud;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.interfaces.IAdapterHechos;
import ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.interfaces.IAdapterSolicitudes;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class GestorSolicitudes {
    private IAdapterSolicitudes adapterSolicitudes;

    public GestorSolicitudes(IAdapterSolicitudes adapterSolicitudes) {
        this.adapterSolicitudes = adapterSolicitudes;
    }

    public List<Solicitud> getSolicitudes() {
        return this.adapterSolicitudes.getSolicitudes();
    }
}
