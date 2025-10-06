package ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.INormalizacionService;
import ar.edu.utn.frba.dds.metaMapa.services.normalizacion.INormalizadorHecho;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Servicio encargado de normalizar hechos aplicando todos los normalizadores disponibles.
 * Centraliza la lógica de normalización y proporciona una interfaz limpia.
 */
@Service
public class NormalizacionService implements INormalizacionService {
    
    private final List<INormalizadorHecho> normalizadores;
    
    public NormalizacionService(List<INormalizadorHecho> normalizadores) {
        this.normalizadores = normalizadores;
    }
    
    @Override
    public Hecho normalizar(Hecho hecho) {
        if (hecho == null) {
            return null;
        }
        
        Hecho hechoNormalizado = hecho;
        
        // Aplicar cada normalizador secuencialmente
        for (INormalizadorHecho normalizador : normalizadores) {
            try {
                hechoNormalizado = normalizador.normalizar(hechoNormalizado);
            } catch (Exception e) {
                // Log del error pero continuar con otros normalizadores
                System.err.println("Error al normalizar hecho con " + 
                                 normalizador.getClass().getSimpleName() + ": " + e.getMessage());
                e.printStackTrace();
            }
        }
        
        return hechoNormalizado;
    }
    
    @Override
    public List<Hecho> normalizar(List<Hecho> hechos) {
        if (hechos == null || hechos.isEmpty()) {
            return hechos;
        }
        
        return hechos.stream()
                .map(this::normalizar)
                .toList();
    }
    
    /**
     * Obtiene información sobre los normalizadores activos.
     */
    public String getEstadoNormalizadores() {
        StringBuilder estado = new StringBuilder();
        estado.append("Normalizadores activos (").append(normalizadores.size()).append("):\n");
        
        for (int i = 0; i < normalizadores.size(); i++) {
            estado.append(String.format("%d. %s\n", 
                i + 1, 
                normalizadores.get(i).getClass().getSimpleName()));
        }
        
        return estado.toString();
    }
}
