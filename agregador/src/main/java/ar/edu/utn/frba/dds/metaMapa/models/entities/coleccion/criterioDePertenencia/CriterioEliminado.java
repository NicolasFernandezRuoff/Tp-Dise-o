package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.CriterioDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("ELIMINADO")
public class CriterioEliminado extends CriterioDePertenencia{

    @Override
    public boolean cumpleCriterio(Hecho hecho){
        return !hecho.isEliminado();
    }

    @Override
    public String toTextoLegible() {
        return "Criterio Eliminado";
    }

    @Override
    public CriterioDTO toDTO() {
        return null;
    }
}
