package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Ubicacion;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.util.Objects;

@Entity
@DiscriminatorColumn(name="UBICACION")
public class CriterioUbicacion extends CriterioDePertenencia {

    @ManyToOne
    @JoinColumn(name = "id", nullable = false)
    private Ubicacion ubicacion;


    public CriterioUbicacion(Ubicacion ubicacion) {
        this.ubicacion = ubicacion;
    }

    public CriterioUbicacion() {}

    @Override
    public boolean cumpleCriterio(Hecho unHecho) {
        return (Objects.equals(unHecho.getUbicacion().getLongitud(), this.ubicacion.getLongitud())) &&
                (Objects.equals(unHecho.getUbicacion().getLatitud(), this.ubicacion.getLatitud()));
    }

    @Override
    public String toTextoLegible() {
        return "Latitud" + ubicacion.getLatitud() + " Longitud" + ubicacion.getLongitud();
    }
}