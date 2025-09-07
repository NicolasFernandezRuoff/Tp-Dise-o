package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;

import java.util.List;

public class MayoriaSimple implements IAlgoritmoConsenso {

    @Override
    public boolean estaConsensuado(Hecho hecho, List<Hecho> hechosSimilares, Coleccion coleccion) {
        // Obtener el total de fuentes disponibles en la colección
        int totalFuentes = coleccion.getFuentes().size();
        
        if (totalFuentes == 0) {
            return false; // No hay fuentes, no puede estar consensuado
        }
        
        // Contar fuentes únicas que tienen este hecho
        long fuentesConHecho = hechosSimilares.stream()
                .map(h -> h.getFuente().getId())
                .distinct()
                .count();
        
        // Para mayoría simple, necesitamos que más de la mitad de las fuentes tengan este hecho
        return fuentesConHecho > (totalFuentes / 2.0);
    }

    @Override
    public String getNombre() {
        return "MAYORIA_SIMPLE";
    }
} 