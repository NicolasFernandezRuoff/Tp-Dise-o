package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.CriterioDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import jakarta.persistence.*;


@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo_criterio")
@Table(name = "criterio_pertenencia")
public abstract class CriterioDePertenencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "crite_id")
    private Long id;

    public abstract boolean cumpleCriterio(Hecho unHecho);
    public abstract String toTextoLegible();

    public abstract CriterioDTO toDTO();

}
