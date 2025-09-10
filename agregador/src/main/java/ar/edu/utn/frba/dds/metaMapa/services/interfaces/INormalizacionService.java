package ar.edu.utn.frba.dds.metaMapa.services.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;

import java.util.List;


public interface INormalizacionService {
    
    /**
     * Normaliza un hecho aplicando todos los normalizadores disponibles.
     */
    Hecho normalizar(Hecho hecho);
    
    /**
     * Normaliza una lista de hechos aplicando todos los normalizadores disponibles.
     * 
     * @param hechos Lista de hechos a normalizar
     * @return Lista de hechos normalizados
     */
    List<Hecho> normalizar(List<Hecho> hechos);
}
