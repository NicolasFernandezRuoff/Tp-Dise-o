package ar.edu.utn.frba.dds.metaMapa.models.entities.consenso;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ConsensoAbsoluto implements IAlgoritmoConsenso {
    
    @Override
    public boolean estaConsensuado(Hecho hecho, List<Hecho> hechosSimilares) {
        if (hechosSimilares.isEmpty()) {
            return false;
        }
        
        // Para consenso absoluto, todos los hechos similares deben ser idénticos
        return !hayConflictos(hechosSimilares) && hechosSimilares.size() >= 2;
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
        return "CONSENSO_ABSOLUTO";
    }
} 