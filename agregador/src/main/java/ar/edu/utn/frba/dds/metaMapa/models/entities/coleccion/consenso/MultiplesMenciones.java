package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;

import java.util.List;

public class MultiplesMenciones implements IAlgoritmoConsenso {

    @Override
    public boolean estaConsensuado(Hecho hechoEvaluado, List<Hecho> hechosSimilares, Coleccion coleccion) {
        if (cantidadTotalFuentes(coleccion) == 0) {
            return false; // No hay fuentes, no puede estar consensuado
        }
        
        return cantidadFuentesConHechoIdentico(hechoEvaluado, hechosSimilares) >= 2; // Al menos 2 fuentes diferentes
    }

    @Override
    public String getNombre() {
        return "MULTIPLES_MENCIONES";
    }
} 