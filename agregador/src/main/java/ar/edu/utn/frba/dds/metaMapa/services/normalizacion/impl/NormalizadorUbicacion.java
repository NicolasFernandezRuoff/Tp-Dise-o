package ar.edu.utn.frba.dds.metaMapa.services.normalizacion.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Ubicacion;
import ar.edu.utn.frba.dds.metaMapa.services.normalizacion.INormalizadorHecho;
import ar.edu.utn.frba.dds.metaMapa.services.normalizacion.utils.HechoNormalizationUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Normalizador para estandarizar las ubicaciones de los hechos.
 * Valida y normaliza coordenadas geográficas y mapea nombres de lugares.
 */
@Component
public class NormalizadorUbicacion implements INormalizadorHecho {
    
    private final Pattern patronLatitud;
    private final Pattern patronLongitud;
    
    public NormalizadorUbicacion() {
        // Patrones para validar coordenadas válidas
        this.patronLatitud = Pattern.compile("^-?([0-8]?[0-9]|90)(\\.[0-9]+)?$");
        this.patronLongitud = Pattern.compile("^-?((1[0-7][0-9])|([0-9]?[0-9]))(\\.[0-9]+)?$|^-?180(\\.0+)?$");
    }
    
    @Override
    public Hecho normalizar(Hecho hecho) {
        if (hecho == null) {
            return hecho;
        }
        
        // Si no tiene ubicación, asignar "Sin Ubicación"
        if (hecho.getUbicacion() == null) {
            Ubicacion ubicacionPorDefecto = new Ubicacion("Sin Ubicación", "Sin Ubicación");
            return HechoNormalizationUtils.actualizarHechoConCambios(hecho, null, null, ubicacionPorDefecto);
        }
        
        Ubicacion ubicacionOriginal = hecho.getUbicacion();
        Ubicacion ubicacionNormalizada = normalizarUbicacion(ubicacionOriginal);
        
        // Solo crear nuevo objeto si realmente cambió
        if (!ubicacionesIguales(ubicacionOriginal, ubicacionNormalizada)) {
            return HechoNormalizationUtils.actualizarHechoConCambios(hecho, null, null, ubicacionNormalizada);
        }
        
        return hecho; // No cambió, devolver el mismo objeto
    }
    
    
    private Ubicacion normalizarUbicacion(Ubicacion ubicacion) {
        String latitud = ubicacion.getLatitud();
        String longitud = ubicacion.getLongitud();
        
        // Primero intentar normalizar como coordenadas numéricas
        String[] coordenadasNormalizadas = normalizarCoordenadas(latitud, longitud);
        if (coordenadasNormalizadas != null) {
            return new Ubicacion(coordenadasNormalizadas[0], coordenadasNormalizadas[1]);
        }
        
        // Si no son coordenadas válidas, usar "Sin Coordenadas"
        System.out.println("ADVERTENCIA: Coordenadas inválidas - lat: " + latitud + ", lng: " + longitud + " - Asignando 'Sin Coordenadas'");
        return new Ubicacion("Sin Coordenadas", "Sin Coordenadas");
    }
    
    private String[] normalizarCoordenadas(String latitud, String longitud) {
        String latitudNormalizada = normalizarCoordenada(latitud, true);
        String longitudNormalizada = normalizarCoordenada(longitud, false);
        
        if (latitudNormalizada != null && longitudNormalizada != null) {
            return new String[]{latitudNormalizada, longitudNormalizada};
        }
        
        return null;
    }
    
    private String normalizarCoordenada(String coordenada, boolean esLatitud) {
        if (coordenada == null || coordenada.trim().isEmpty()) {
            return null;
        }
        
        // Limpiar la coordenada
        String coordenadaLimpia = coordenada.trim()
                .replace(",", ".")  // Reemplazar comas por puntos
                .replace("°", "")   // Remover símbolos de grados
                .replace("'", "")   // Remover comillas simples
                .replace("\"", "")  // Remover comillas dobles
                .replaceAll("[^-0-9.]", ""); // Mantener solo números, puntos y signo negativo
        
        try {
            double valor = Double.parseDouble(coordenadaLimpia);
            
            // Validar rangos
            if (esLatitud) {
                if (valor >= -90 && valor <= 90) {
                    return String.format("%.6f", valor); // 6 decimales de precisión
                }
            } else {
                if (valor >= -180 && valor <= 180) {
                    return String.format("%.6f", valor); // 6 decimales de precisión
                }
            }
        } catch (NumberFormatException e) {
            // No es un número válido
        }
        
        return null;
    }
    
    
    private boolean ubicacionesIguales(Ubicacion ubi1, Ubicacion ubi2) {
        if (ubi1 == null && ubi2 == null) return true;
        if (ubi1 == null || ubi2 == null) return false;
        
        return ubi1.getLatitud().equals(ubi2.getLatitud()) && 
               ubi1.getLongitud().equals(ubi2.getLongitud());
    }
    

}
