package ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Solicitud;

import java.util.List;

public interface IAdapterSolicitudes extends BasicAdapterInterface {
    List<Solicitud> getSolicitudes();
}
