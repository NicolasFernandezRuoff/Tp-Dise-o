package ar.edu.utn.frba.dds.metaMapa.models.entities.consenso;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class MayoriaSimple implements IAlgoritmoConsenso {
    
    @Override
    public boolean estaConsensuado(Hecho hecho, List<Hecho> hechosSimilares) {
        if (hechosSimilares.isEmpty()) {
            return false;
        }
        
        // Obtener todas las fuentes disponibles en la colección
        Map<String, List<Hecho>> hechosPorFuente = hechosSimilares.stream()
                .collect(Collectors.groupingBy(h -> h.getOrigen() + "_" + h.getIdFuente()));
        
        // Contar cuántas fuentes contienen este hecho
        long fuentesConHecho = hechosPorFuente.size();
        
        // Para mayoría simple, necesitamos al menos la mitad de las fuentes
        // Como no tenemos acceso directo al total de fuentes, asumimos que si hay
        // múltiples fuentes con el mismo hecho, está consensuado
        return fuentesConHecho >= 2 && !hayConflictos(hechosSimilares);
    }
    
    private boolean hayConflictos(List<Hecho> hechosSimilares) {
        if (hechosSimilares.isEmpty()) {
            return false;
        }
        
        Hecho primerHecho = hechosSimilares.get(0);
        
        return hechosSimilares.stream().anyMatch(hecho -> 
            !hecho.getDescripcion().equals(primerHecho.getDescripcion()) ||
            !hecho.getCategoria().equals(primerHecho.getCategoria()) ||
            !hecho.getUbicacion().equals(primerHecho.getUbicacion()) ||
            !hecho.getFechaAcontecimiento().equals(primerHecho.getFechaAcontecimiento())
        );
    }
    
    @Override
    public String getNombre() {
        return "MAYORIA_SIMPLE";
    }
} 