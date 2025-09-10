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
 * Normalizador para estandarizar únicamente el municipio de los hechos.
 * Mapea diferentes variaciones de nombres de municipios a un formato estándar.
 */
/*
@Component
public class NormalizadorMunicipio implements INormalizadorHecho {
    
    private final Map<String, String> mapeosMunicipios;
    
    @Autowired
    public NormalizadorMunicipio(@Qualifier("mapeosMunicipiosConfig") Map<String, String> mapeosConfig) {
        this.mapeosMunicipios = new HashMap<>(mapeosConfig);
    }
    
    @Override
    public Hecho normalizar(Hecho hecho) {
        if (hecho == null || hecho.getUbicacion() == null) {
            return hecho;
        }
        
        String municipioOriginal = obtenerMunicipio(hecho.getUbicacion());
        String municipioNormalizado = normalizarMunicipio(municipioOriginal, obtenerProvincia(hecho.getUbicacion()));
        
        // Solo crear nuevo objeto si realmente cambió
        if (!municipiosIguales(municipioOriginal, municipioNormalizado)) {
            UbicacionCompleta nuevaUbicacion = crearUbicacionConMunicipioNormalizado(
                hecho.getUbicacion(), municipioNormalizado);
            
            return HechoNormalizationUtils.actualizarHechoConCambios(hecho, null, null, nuevaUbicacion);
        }
        
        return hecho; // No cambió, devolver el mismo objeto
    }
    
    private String obtenerMunicipio(Object ubicacion) {
        if (ubicacion instanceof UbicacionCompleta uc) {
            return uc.getMunicipio();
        }
        return null;
    }
    
    private String obtenerProvincia(Object ubicacion) {
        if (ubicacion instanceof UbicacionCompleta uc) {
            return uc.getProvincia();
        }
        return null;
    }
    
    private UbicacionCompleta crearUbicacionConMunicipioNormalizado(Object ubicacionOriginal, String municipioNormalizado) {
        if (ubicacionOriginal instanceof UbicacionCompleta original) {
            return new UbicacionCompleta(
                original.getLatitud(),
                original.getLongitud(),
                original.getCalleAltura(),
                original.getLocalidad(),
                municipioNormalizado,  // ← Solo cambia el municipio
                original.getProvincia(),
                original.getPais()
            );
        }
        
        // Si no es UbicacionCompleta, crear una nueva solo con municipio
        UbicacionCompleta nueva = new UbicacionCompleta("Sin Coordenadas", "Sin Coordenadas");
        nueva.setMunicipio(municipioNormalizado);
        return nueva;
    }
    
    private String normalizarMunicipio(String municipio, String provincia) {
        if (municipio == null || municipio.trim().isEmpty()) {
            return "Sin Municipio"; // Por defecto
        }
        
        String municipioLimpio = normalizarTexto(municipio);
        String provinciaLimpia = provincia != null ? normalizarTexto(provincia) : "";
        
        // Buscar en el mapeo con contexto de provincia
        for (Map.Entry<String, String> entry : mapeosMunicipios.entrySet()) {
            String clave = entry.getKey();
            if (clave.contains(provinciaLimpia) && municipioLimpio.contains(clave.substring(clave.lastIndexOf(".") + 1))) {
                return entry.getValue();
            }
        }
        
        // Buscar sin contexto de provincia
        String municipioMapeado = mapeosMunicipios.get(municipioLimpio);
        if (municipioMapeado != null) {
            return municipioMapeado;
        }
        
        // Buscar por coincidencias parciales
        for (Map.Entry<String, String> entry : mapeosMunicipios.entrySet()) {
            if (municipioLimpio.contains(entry.getKey()) || entry.getKey().contains(municipioLimpio)) {
                return entry.getValue();
            }
        }
        
        // Si no se encuentra mapeo, capitalizar
        return capitalizarPalabras(municipio.trim());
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
    
    private boolean municipiosIguales(String municipio1, String municipio2) {
        if (municipio1 == null && municipio2 == null) return true;
        if (municipio1 == null || municipio2 == null) return false;
        return municipio1.equals(municipio2);
    }
}
 */
