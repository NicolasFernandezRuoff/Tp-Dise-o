package ar.edu.utn.frba.dds.metaMapa.services.normalizacion.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.UbicacionCompleta;
import ar.edu.utn.frba.dds.metaMapa.services.normalizacion.INormalizadorHecho;
import ar.edu.utn.frba.dds.metaMapa.services.normalizacion.utils.HechoNormalizationUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.util.HashMap;
import java.util.Map;

/**
 * Normalizador para estandarizar únicamente el país de los hechos.
 * Mapea diferentes variaciones de nombres de países a un formato estándar.
 */
/*
@Component
public class NormalizadorPais implements INormalizadorHecho {
    
    private final Map<String, String> mapeosPaises;
    
    @Autowired
    public NormalizadorPais(@Qualifier("mapeosPaisesConfig") Map<String, String> mapeosConfig) {
        this.mapeosPaises = new HashMap<>(mapeosConfig);
    }
    
    @Override
    public Hecho normalizar(Hecho hecho) {
        if (hecho == null || hecho.getUbicacion() == null) {
            return hecho;
        }
        
        String paisOriginal = obtenerPais(hecho.getUbicacion());
        String paisNormalizado = normalizarPais(paisOriginal);
        
        // Solo crear nuevo objeto si realmente cambió
        if (!paisesIguales(paisOriginal, paisNormalizado)) {
            UbicacionCompleta nuevaUbicacion = crearUbicacionConPaisNormalizado(
                hecho.getUbicacion(), paisNormalizado);
            
            return HechoNormalizationUtils.actualizarHechoConCambios(hecho, null, null, nuevaUbicacion);
        }
        
        return hecho; // No cambió, devolver el mismo objeto
    }
    
    private String obtenerPais(Object ubicacion) {
        if (ubicacion instanceof UbicacionCompleta uc) {
            return uc.getPais();
        }
        return null;
    }
    
    private UbicacionCompleta crearUbicacionConPaisNormalizado(Object ubicacionOriginal, String paisNormalizado) {
        if (ubicacionOriginal instanceof UbicacionCompleta original) {
            return new UbicacionCompleta(
                original.getLatitud(),
                original.getLongitud(),
                original.getCalleAltura(),
                original.getLocalidad(),
                original.getMunicipio(),
                original.getProvincia(),
                paisNormalizado  // ← Solo cambia el país
            );
        }
        
        // Si no es UbicacionCompleta, crear una nueva solo con país
        UbicacionCompleta nueva = new UbicacionCompleta("Sin Coordenadas", "Sin Coordenadas");
        nueva.setPais(paisNormalizado);
        return nueva;
    }
    
    private String normalizarPais(String pais) {
        if (pais == null || pais.trim().isEmpty()) {
            return "Sin Pais"; // Por defecto
        }
        
        String paisLimpio = normalizarTexto(pais);
        
        // Buscar en el mapeo directo
        String paisMapeado = mapeosPaises.get(paisLimpio);
        if (paisMapeado != null) {
            return paisMapeado;
        }
        
        // Buscar por coincidencias parciales
        for (Map.Entry<String, String> entry : mapeosPaises.entrySet()) {
            if (paisLimpio.contains(entry.getKey()) || entry.getKey().contains(paisLimpio)) {
                return entry.getValue();
            }
        }
        
        // Si no se encuentra mapeo, capitalizar
        return capitalizarPalabras(pais.trim());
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
    
    private boolean paisesIguales(String pais1, String pais2) {
        if (pais1 == null && pais2 == null) return true;
        if (pais1 == null || pais2 == null) return false;
        return pais1.equals(pais2);
    }
}
 */
