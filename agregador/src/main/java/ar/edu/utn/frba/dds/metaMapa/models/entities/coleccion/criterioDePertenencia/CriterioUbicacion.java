package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.CriterioDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Ubicacion;
import jakarta.persistence.*;
import lombok.Data;

import java.util.Objects;

@Entity
@Data
@DiscriminatorValue("UBICACION")
public class CriterioUbicacion extends CriterioDePertenencia {

    @ManyToOne
    @JoinColumn(name = "ubicacion_id", referencedColumnName = "id", nullable = true)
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

    @Override
    public CriterioDTO toDTO() {
        return null;
    }
}