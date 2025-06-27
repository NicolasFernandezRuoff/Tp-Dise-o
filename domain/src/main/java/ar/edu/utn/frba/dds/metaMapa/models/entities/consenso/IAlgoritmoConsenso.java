package ar.edu.utn.frba.dds.metaMapa.models.entities.consenso;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import java.util.List;

public interface IAlgoritmoConsenso {
    /**
     * Determina si un hecho está consensuado según el algoritmo específico
     * @param hecho El hecho a evaluar
     * @param hechosSimilares Lista de hechos similares (mismo título) de diferentes fuentes
     * @return true si el hecho está consensuado, false en caso contrario
     */
    boolean estaConsensuado(Hecho hecho, List<Hecho> hechosSimilares);
    
    /**
     * Obtiene el nombre del algoritmo
     * @return Nombre del algoritmo de consenso
     */
    String getNombre();
} 