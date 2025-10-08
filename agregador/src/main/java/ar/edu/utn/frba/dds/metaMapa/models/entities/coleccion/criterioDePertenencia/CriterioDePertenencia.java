
package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.patronCriteria.CriterioAND;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.patronCriteria.CriterioNOT;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.patronCriteria.CriterioOR;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import jakarta.persistence.*;
import lombok.Getter;


@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@Table(name = "criterio_pertenencia")
public abstract class CriterioDePertenencia {

    @Getter
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long crite_id;


    public abstract boolean cumpleCriterio(Hecho unHecho);
    public abstract String toTextoLegible();
    // Los metodos que tienen default son conocidos por todas las clases que implementan la interfaz
    // y no es necesario que las overrideen como el cumpleCriterio

    public CriterioDePertenencia and(CriterioDePertenencia otroCriterio) {
        return new CriterioAND(this, otroCriterio);
    }

    public CriterioDePertenencia or(CriterioDePertenencia otroCriterio) {
        return new CriterioOR(this, otroCriterio);
    }

    public CriterioDePertenencia not() {
        return new CriterioNOT(this);
    }

}



