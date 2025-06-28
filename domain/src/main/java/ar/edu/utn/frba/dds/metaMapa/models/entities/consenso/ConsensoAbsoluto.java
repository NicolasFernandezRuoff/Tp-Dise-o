package ar.edu.utn.frba.dds.metaMapa.models.entities.consenso;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.keys.FuenteKey;

import java.util.List;

public class ConsensoAbsoluto implements IAlgoritmoConsenso {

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
        
        // Para consenso absoluto, todas las fuentes deben tener este hecho
        return fuentesConHecho == totalFuentes;
    }

    @Override
    public String getNombre() {
        return "CONSENSO_ABSOLUTO";
    }
} 