package ar.edu.utn.frba.dds.metaMapa.models.entities.consenso;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import java.util.List;

public class SinConsenso implements AlgoritmoConsenso {
    
    @Override
    public boolean estaConsensuado(Hecho hecho, List<Hecho> hechosSimilares) {
        // Sin algoritmo de consenso, todos los hechos se consideran consensuados
        return true;
    }
    
    @Override
    public String getNombre() {
        return "SIN_CONSENSO";
    }
} 