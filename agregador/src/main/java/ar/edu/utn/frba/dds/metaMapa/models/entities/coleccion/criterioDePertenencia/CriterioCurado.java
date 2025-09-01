package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;

import java.util.Set;


public class CriterioCurado implements CriterioDePertenencia {

    // ids de los hechos de la colección en especificico
    private final Set<Long> idsConsensuados;

    public CriterioCurado(Set<Long> idsConsensuados) {
        this.idsConsensuados = idsConsensuados;
    }

    @Override
    public boolean cumpleCriterio(Hecho hecho) {
        return idsConsensuados.contains(hecho.getId());
    }
}
