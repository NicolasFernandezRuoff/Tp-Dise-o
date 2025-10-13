package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import java.util.List;

public class SinConsenso implements IAlgoritmoConsenso {
    
    @Override
    public boolean estaConsensuado(Hecho hecho, List<Hecho> hechosSimilares, Coleccion coleccion) {
        // Sin algoritmo de consenso, todos los hechos se consideran consensuados
        return true;
    }
    
    @Override
    public String getNombre() {
        return "SIN_CONSENSO";
    }
} 