package ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;

import java.util.List;

public class ConsensoAbsoluto implements IAlgoritmoConsenso {

    @Override
    public boolean estaConsensuado(Hecho hecho, List<Hecho> hechosSimilares, Coleccion coleccion) {



        // Obtener el total de fuentes disponibles en la colección
        int totalFuentes = coleccion.getFuentes().size();
        if (totalFuentes == 0) {
            return false; // No hay fuentes, no puede estar consensuado
        }
        
        // Contar fuentes únicas que tienen este hecho

        System.out.println("Estramos a la logica de consenso absoluto, el titulo del hecho es" + hecho.getTitulo());
        hechosSimilares.forEach(h -> System.out.println("Estramos a la logica de consenso absoluto, el titulo del hecho PARECIDO ES" + h.getTitulo()));
        long fuentesConHecho = hechosSimilares.stream()
                .map(h -> h.getFuente().getId())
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