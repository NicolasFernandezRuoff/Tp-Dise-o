package ar.edu.utn.frba.dds.metaMapa.models.entities.consenso;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.keys.FuenteKey;

import java.util.List;

public class MayoriaSimple implements IAlgoritmoConsenso {

    @Override
    public boolean estaConsensuado(Hecho hecho, List<Hecho> hechosSimilares, Coleccion coleccion) {
        // Obtener el total de fuentes disponibles en la colección
        int totalFuentes = coleccion.getFuentesKeys().size();
        
        if (totalFuentes == 0) {
            return false; // No hay fuentes, no puede estar consensuado
        }
        
        // Contar fuentes únicas que tienen este hecho
        long fuentesConHecho = hechosSimilares.stream()
                .map(Hecho::getFuenteKey)
                .map(FuenteKey::getFuente)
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