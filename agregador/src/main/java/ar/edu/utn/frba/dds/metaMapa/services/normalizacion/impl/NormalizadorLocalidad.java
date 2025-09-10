/**
package ar.edu.utn.frba.dds.metaMapa.services.normalizacion.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.UbicacionCompleta;
import ar.edu.utn.frba.dds.metaMapa.services.normalizacion.INormalizadorHecho;
import ar.edu.utn.frba.dds.metaMapa.services.normalizacion.utils.HechoNormalizationUtils;
import org.springframework.stereotype.Component;

import java.text.Normalizer;

/**
 * Normalizador para estandarizar únicamente la localidad de los hechos.
 * Normaliza el formato y asigna valores por defecto cuando es necesario.
 */
/*
@Component
public class NormalizadorLocalidad implements INormalizadorHecho {
    
    @Override
    public Hecho normalizar(Hecho hecho) {
        if (hecho == null || hecho.getUbicacion() == null) {
            return hecho;
        }
        
        String localidadOriginal = obtenerLocalidad(hecho.getUbicacion());
        String localidadNormalizada = normalizarLocalidad(localidadOriginal);
        
        // Solo crear nuevo objeto si realmente cambió
        if (!localidadesIguales(localidadOriginal, localidadNormalizada)) {
            UbicacionCompleta nuevaUbicacion = crearUbicacionConLocalidadNormalizada(
                hecho.getUbicacion(), localidadNormalizada);
            
            return HechoNormalizationUtils.actualizarHechoConCambios(hecho, null, null, nuevaUbicacion);
        }
        
        return hecho; // No cambió, devolver el mismo objeto
    }
    
    private String obtenerLocalidad(Object ubicacion) {
        if (ubicacion instanceof UbicacionCompleta uc) {
            return uc.getLocalidad();
        }
        return null;
    }
    
    private UbicacionCompleta crearUbicacionConLocalidadNormalizada(Object ubicacionOriginal, String localidadNormalizada) {
        if (ubicacionOriginal instanceof UbicacionCompleta original) {
            return new UbicacionCompleta(
                original.getLatitud(),
                original.getLongitud(),
                original.getCalleAltura(),
                localidadNormalizada,  // ← Solo cambia la localidad
                original.getMunicipio(),
                original.getProvincia(),
                original.getPais()
            );
        }
        
        // Si no es UbicacionCompleta, crear una nueva solo con localidad
        UbicacionCompleta nueva = new UbicacionCompleta("Sin Coordenadas", "Sin Coordenadas");
        nueva.setLocalidad(localidadNormalizada);
        return nueva;
    }
    
    private String normalizarLocalidad(String localidad) {
        if (localidad == null || localidad.trim().isEmpty()) {
            return "Sin Localidad"; // Por defecto
        }
        
        String localidadLimpia = localidad.trim();
        
        // Normalizar texto básico
        String localidadNormalizada = normalizarTexto(localidadLimpia);
        
        // Si después de normalizar queda muy poco texto, usar por defecto
        if (localidadNormalizada.length() <= 2) {
            return "Sin Localidad";
        }
        
        // Capitalizar palabras
        return capitalizarPalabras(localidadLimpia);
    }
    
    private String normalizarTexto(String texto) {
        if (texto == null) return "";
        
        return Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")  // Remover acentos
                .toLowerCase()
                .replaceAll("[^a-z0-9\\s]", " ")  // Solo letras, números y espacios
                .replaceAll("\\s+", " ")  // Normalizar espacios
                .trim();
    }
    
    private String capitalizarPalabras(String texto) {
        String[] palabras = texto.toLowerCase().split("\\s+");
        StringBuilder resultado = new StringBuilder();
        
        for (int i = 0; i < palabras.length; i++) {
            if (i > 0) {
                resultado.append(" ");
            }
            if (palabras[i].length() > 0) {
                resultado.append(Character.toUpperCase(palabras[i].charAt(0)))
                         .append(palabras[i].substring(1));
            }
        }
        
        return resultado.toString();
    }
    
    private boolean localidadesIguales(String localidad1, String localidad2) {
        if (localidad1 == null && localidad2 == null) return true;
        if (localidad1 == null || localidad2 == null) return false;
        return localidad1.equals(localidad2);
    }
}
 */