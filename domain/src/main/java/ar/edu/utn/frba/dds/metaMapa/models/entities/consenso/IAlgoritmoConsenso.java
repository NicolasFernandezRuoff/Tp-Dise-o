package ar.edu.utn.frba.dds.metaMapa.models.entities.consenso;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import java.util.List;

public interface IAlgoritmoConsenso {
    /**
     * Determina si un hecho está consensuado según el algoritmo específico
     * @param hecho El hecho a evaluar
     * @param hechosSimilares Lista de hechos similares (mismo título) de diferentes fuentes
     */
    boolean estaConsensuado(Hecho hecho, List<Hecho> hechosSimilares);
    
    /**
     * Obtiene el nombre del algoritmo
     */
    String getNombre();
} 