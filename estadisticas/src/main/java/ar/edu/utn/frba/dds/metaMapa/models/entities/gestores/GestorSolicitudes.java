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
public class GestorSolicitudes implements IGestor {
    private IAdapterSolicitudes adapterSolicitudes;
    private List<Solicitud> solicitudes;

    public GestorSolicitudes(IAdapterSolicitudes adapterSolicitudes) {
        this.adapterSolicitudes = adapterSolicitudes;
    }

    public void findAll() {
        List<Solicitud> solicitudes = this.adapterSolicitudes.getSolicitudes();
        this.solicitudes.addAll(solicitudes);
    }
}
