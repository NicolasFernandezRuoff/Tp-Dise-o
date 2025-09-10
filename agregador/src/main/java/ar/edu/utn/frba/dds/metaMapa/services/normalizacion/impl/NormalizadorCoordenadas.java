
package ar.edu.utn.frba.dds.metaMapa.services.normalizacion.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.UbicacionCompleta;
import ar.edu.utn.frba.dds.metaMapa.services.normalizacion.INormalizadorHecho;
import ar.edu.utn.frba.dds.metaMapa.services.normalizacion.utils.HechoNormalizationUtils;
import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

/**
 * Normalizador para estandarizar únicamente las coordenadas geográficas de los hechos.
 * Valida y normaliza latitud y longitud de manera independiente.
 */
/*
@Component
public class NormalizadorCoordenadas implements INormalizadorHecho {
    
    private final Pattern patronLatitud;
    private final Pattern patronLongitud;
    
    public NormalizadorCoordenadas() {
        // Patrones para validar coordenadas válidas
        this.patronLatitud = Pattern.compile("^-?([0-8]?[0-9]|90)(\\.[0-9]+)?$");
        this.patronLongitud = Pattern.compile("^-?((1[0-7][0-9])|([0-9]?[0-9]))(\\.[0-9]+)?$|^-?180(\\.0+)?$");
    }
    
    @Override
    public Hecho normalizar(Hecho hecho) {
        if (hecho == null || hecho.getUbicacion() == null) {
            return hecho;
        }
        
        // Trabajar solo con coordenadas, independiente del resto
        String latitudOriginal = obtenerLatitud(hecho.getUbicacion());
        String longitudOriginal = obtenerLongitud(hecho.getUbicacion());
        
        String latitudNormalizada = normalizarCoordenada(latitudOriginal, true);
        String longitudNormalizada = normalizarCoordenada(longitudOriginal, false);
        
        // Solo crear nuevo objeto si las coordenadas realmente cambiaron
        if (!coordenadasIguales(latitudOriginal, latitudNormalizada) || 
            !coordenadasIguales(longitudOriginal, longitudNormalizada)) {
            
            UbicacionCompleta nuevaUbicacion = crearUbicacionConCoordenadasNormalizadas(
                hecho.getUbicacion(), latitudNormalizada, longitudNormalizada);
            return null;
            // return HechoNormalizationUtils.actualizarHechoConCambios(hecho, null, null, nuevaUbicacion);
        }
        
        return hecho; // No cambió, devolver el mismo objeto
    }
    
    private String obtenerLatitud(Object ubicacion) {
        if (ubicacion instanceof UbicacionCompleta uc) {
            return uc.getLatitud();
        }
        // Aquí podrías manejar otros tipos de ubicación si es necesario
        return null;
    }
    
    private String obtenerLongitud(Object ubicacion) {
        if (ubicacion instanceof UbicacionCompleta uc) {
            return uc.getLongitud();
        }
        // Aquí podrías manejar otros tipos de ubicación si es necesario
        return null;
    }
    
    private UbicacionCompleta crearUbicacionConCoordenadasNormalizadas(Object ubicacionOriginal, 
                                                                      String latitudNormalizada, 
                                                                      String longitudNormalizada) {
        if (ubicacionOriginal instanceof UbicacionCompleta original) {
            return new UbicacionCompleta(
                latitudNormalizada,
                longitudNormalizada,
                original.getCalleAltura(),
                original.getLocalidad(),
                original.getMunicipio(),
                original.getProvincia(),
                original.getPais()
            );
        }
        
        // Si no es UbicacionCompleta, crear una nueva solo con coordenadas
        return new UbicacionCompleta(latitudNormalizada, longitudNormalizada);
    }
    
    private String normalizarCoordenada(String coordenada, boolean esLatitud) {
        if (coordenada == null || coordenada.trim().isEmpty()) {
            return "Sin Coordenadas";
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
        
        // Si no es válida, asignar valor por defecto
        System.out.println("ADVERTENCIA: Coordenada inválida - " + coordenada + " - Asignando 'Sin Coordenadas'");
        return "Sin Coordenadas";
    }
    
    private boolean coordenadasIguales(String coord1, String coord2) {
        if (coord1 == null && coord2 == null) return true;
        if (coord1 == null || coord2 == null) return false;
        return coord1.equals(coord2);
    }
}
 */