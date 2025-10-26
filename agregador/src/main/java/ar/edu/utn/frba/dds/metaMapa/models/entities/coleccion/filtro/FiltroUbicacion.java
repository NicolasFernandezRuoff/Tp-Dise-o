package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.filtro;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Ubicacion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.filtro.Filtro;

import java.util.Objects;


public class FiltroUbicacion extends Filtro {

    private Ubicacion ubicacion;


    public FiltroUbicacion(Ubicacion ubicacion) {
        this.ubicacion = ubicacion;
    }

    public FiltroUbicacion() {}

    @Override
    public boolean cumpleFiltro(Hecho unHecho) {
        return (Objects.equals(unHecho.getUbicacion().getLongitud(), this.ubicacion.getLongitud())) &&
                (Objects.equals(unHecho.getUbicacion().getLatitud(), this.ubicacion.getLatitud()));
    }

    @Override
    public String toTextoLegible() {
        return "Latitud" + ubicacion.getLatitud() + " Longitud" + ubicacion.getLongitud();
    }
}