package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;

import java.util.List;

public class MultiplesMenciones implements IAlgoritmoConsenso {

    @Override
    public boolean estaConsensuado(Hecho hecho, List<Hecho> hechosSimilares, Coleccion coleccion) {
        // Un hecho está consensuado si aparece en múltiples fuentes
        long fuentesUnicas = hechosSimilares.stream()
                .map(h -> h.getFuente().getId())
                .distinct()
                .count();
        
        return fuentesUnicas >= 2; // Al menos 2 fuentes diferentes
    }

    @Override
    public String getNombre() {
        return "MULTIPLES_MENCIONES";
    }
} 