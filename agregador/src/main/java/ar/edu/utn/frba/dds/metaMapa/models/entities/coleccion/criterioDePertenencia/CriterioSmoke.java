package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorColumn(name="SMOKE")
public class CriterioSmoke extends CriterioDePertenencia {

    @Override
    public boolean cumpleCriterio(Hecho unHecho) {
        return true;
    }

    @Override
    public String toTextoLegible() {
        return "CriterioSmoke";
    }
}
