package ar.edu.utn.frba.dds.metaMapa.models.entities.consenso;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class MultiplesMenciones implements IAlgoritmoConsenso {
    
    @Override
    public boolean estaConsensuado(Hecho hecho, List<Hecho> hechosSimilares) {
        if (hechosSimilares.size() < 2) {
            return false; // Necesitamos al menos 2 fuentes
        }
        
        // Agrupar por fuentes únicas (origen + idFuente)
        Map<String, List<Hecho>> hechosPorFuente = hechosSimilares.stream()
                .collect(Collectors.groupingBy(h -> h.getOrigen() + "_" + h.getIdFuente()));
        
        // Verificar que al menos 2 fuentes diferentes contengan el hecho
        if (hechosPorFuente.size() < 2) {
            return false;
        }
        
        // Verificar que no haya conflictos (hechos con mismo título pero diferentes atributos)
        return !hayConflictos(hechosSimilares);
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
        return "MULTIPLES_MENCIONES";
    }
} 