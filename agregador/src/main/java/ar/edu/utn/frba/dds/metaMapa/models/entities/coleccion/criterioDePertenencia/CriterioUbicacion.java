package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Ubicacion;
import java.util.Objects;

public class CriterioUbicacion implements CriterioDePertenencia {
    private final Ubicacion ubicacion;

    public CriterioUbicacion(Ubicacion ubicacion) {
        this.ubicacion = ubicacion;
    }

    @Override
    public boolean cumpleCriterio(Hecho unHecho) {
        return (Objects.equals(unHecho.getUbicacion().getLongitud(), this.ubicacion.getLongitud())) &&
                (Objects.equals(unHecho.getUbicacion().getLatitud(), this.ubicacion.getLatitud()));
    }

    @Override
    public String toString() {
        return "Latitud" + ubicacion.getLatitud() + " Longitud" + ubicacion.getLongitud();
    }
}