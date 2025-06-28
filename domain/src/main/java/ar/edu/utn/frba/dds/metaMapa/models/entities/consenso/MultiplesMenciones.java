package ar.edu.utn.frba.dds.metaMapa.models.entities.consenso;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.keys.FuenteKey;

import java.util.List;

public class MultiplesMenciones implements IAlgoritmoConsenso {

    @Override
    public boolean estaConsensuado(Hecho hecho, List<Hecho> hechosSimilares, Coleccion coleccion) {
        // Un hecho está consensuado si aparece en múltiples fuentes
        long fuentesUnicas = hechosSimilares.stream()
                .map(Hecho::getFuenteKey)
                .map(FuenteKey::getFuente)
                .distinct()
                .count();
        
        return fuentesUnicas >= 2; // Al menos 2 fuentes diferentes
    }

    @Override
    public String getNombre() {
        return "MULTIPLES_MENCIONES";
    }
} 