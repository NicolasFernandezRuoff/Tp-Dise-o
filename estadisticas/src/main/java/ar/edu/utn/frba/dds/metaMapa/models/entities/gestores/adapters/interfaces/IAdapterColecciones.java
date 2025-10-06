package ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Coleccion;

import java.util.List;

public interface IAdapterColecciones extends BasicAdapterInterface {
    List<Coleccion> getColecciones();
}
