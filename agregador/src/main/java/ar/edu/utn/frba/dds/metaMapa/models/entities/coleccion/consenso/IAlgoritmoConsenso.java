package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;

import java.util.List;

public interface IAlgoritmoConsenso {
    
    /**
     * Evalúa si un hecho está consensuado según el algoritmo específico
     * @param hechosSimilares Lista de hechos similares para comparar
     * @param coleccion La colección que contiene las fuentes disponibles
     * @return true si el hecho está consensuado, false en caso contrario
     */
    boolean estaConsensuado(Hecho hecho, List<Hecho> hechosSimilares, Coleccion coleccion);
    
    /**
     * Obtiene el nombre del algoritmo
     * @return String con el nombre del algoritmo
     */
    String getNombre();

    /**
     * Obtiene la cantidad de fuentes con hecho identico
     * @param hechoEvaluado
     * @param hechosSimilares
     * @return
     */
    default long cantidadFuentesConHechoIdentico(Hecho hechoEvaluado, List<Hecho> hechosSimilares) {
        return hechosSimilares.stream()
                .filter(h -> h.equals(hechoEvaluado))
                .map(h -> h.getFuente().getId())
                .distinct()
                .count();
    }

    default long cantidadTotalFuentes(Coleccion coleccion) {
        return coleccion.getFuentes().size();
    }
} 