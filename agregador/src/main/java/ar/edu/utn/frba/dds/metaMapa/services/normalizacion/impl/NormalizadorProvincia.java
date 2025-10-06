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
 * Normalizador para estandarizar únicamente la provincia de los hechos.
 * Mapea diferentes variaciones de nombres de provincias a un formato estándar.
 */
/*
@Component
public class NormalizadorProvincia implements INormalizadorHecho {
    
    private final Map<String, String> mapeosProvincias;
    
    @Autowired
    public NormalizadorProvincia(@Qualifier("mapeosProvinciasConfig") Map<String, String> mapeosConfig) {
        this.mapeosProvincias = new HashMap<>(mapeosConfig);
    }
    
    @Override
    public Hecho normalizar(Hecho hecho) {
        if (hecho == null || hecho.getUbicacion() == null) {
            return hecho;
        }
        
        String provinciaOriginal = obtenerProvincia(hecho.getUbicacion());
        String provinciaNormalizada = normalizarProvincia(provinciaOriginal);
        
        // Solo crear nuevo objeto si realmente cambió
        if (!provinciasIguales(provinciaOriginal, provinciaNormalizada)) {
            UbicacionCompleta nuevaUbicacion = crearUbicacionConProvinciaNormalizada(
                hecho.getUbicacion(), provinciaNormalizada);
            
            return HechoNormalizationUtils.actualizarHechoConCambios(hecho, null, null, nuevaUbicacion);
        }
        
        return hecho; // No cambió, devolver el mismo objeto
    }
    
    private String obtenerProvincia(Object ubicacion) {
        if (ubicacion instanceof UbicacionCompleta uc) {
            return uc.getProvincia();
        }
        return null;
    }
    
    private UbicacionCompleta crearUbicacionConProvinciaNormalizada(Object ubicacionOriginal, String provinciaNormalizada) {
        if (ubicacionOriginal instanceof UbicacionCompleta original) {
            return new UbicacionCompleta(
                original.getLatitud(),
                original.getLongitud(),
                original.getCalleAltura(),
                original.getLocalidad(),
                original.getMunicipio(),
                provinciaNormalizada,  // ← Solo cambia la provincia
                original.getPais()
            );
        }
        
        // Si no es UbicacionCompleta, crear una nueva solo con provincia
        UbicacionCompleta nueva = new UbicacionCompleta("Sin Coordenadas", "Sin Coordenadas");
        nueva.setProvincia(provinciaNormalizada);
        return nueva;
    }
    
    private String normalizarProvincia(String provincia) {
        if (provincia == null || provincia.trim().isEmpty()) {
            return "Sin Provincia"; // Por defecto
        }
        
        String provinciaLimpia = normalizarTexto(provincia);
        
        // Buscar en el mapeo directo
        String provinciaMapeada = mapeosProvincias.get(provinciaLimpia);
        if (provinciaMapeada != null) {
            return provinciaMapeada;
        }
        
        // Buscar por coincidencias parciales
        for (Map.Entry<String, String> entry : mapeosProvincias.entrySet()) {
            if (provinciaLimpia.contains(entry.getKey()) || entry.getKey().contains(provinciaLimpia)) {
                return entry.getValue();
            }
        }
        
        // Si no se encuentra mapeo, capitalizar
        return capitalizarPalabras(provincia.trim());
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
    
    private boolean provinciasIguales(String provincia1, String provincia2) {
        if (provincia1 == null && provincia2 == null) return true;
        if (provincia1 == null || provincia2 == null) return false;
        return provincia1.equals(provincia2);
    }
}

 */
