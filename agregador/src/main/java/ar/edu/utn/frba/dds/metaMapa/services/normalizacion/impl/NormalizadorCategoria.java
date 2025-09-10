package ar.edu.utn.frba.dds.metaMapa.services.normalizacion.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.services.normalizacion.INormalizadorHecho;
import ar.edu.utn.frba.dds.metaMapa.services.normalizacion.utils.HechoNormalizationUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Normalizador para estandarizar las categorías de los hechos.
 * Mapea diferentes variaciones de nombres de categorías a un formato estándar.
 */
/*
@Component
public class NormalizadorCategoria implements INormalizadorHecho {
    
    private final Map<String, String> mapeosCategorias;
    
    @Autowired
    public NormalizadorCategoria(@Qualifier("mapeosCategoriasConfig") Map<String, String> mapeosConfig) {
        this.mapeosCategorias = new HashMap<>(mapeosConfig);
        // Agregar mapeos adicionales programáticos si es necesario
        agregarMapeosProgramaticos();
    }
    
    @Override
    public Hecho normalizar(Hecho hecho) {
        if (hecho == null) {
            return hecho;
        }
        
        // Si no tiene categoría, asignar "Sin Categoría"
        if (hecho.getCategoria() == null) {
            Categoria categoriaPorDefecto = new Categoria("Sin Categoría");
            return HechoNormalizationUtils.actualizarHechoConCambios(hecho, null, categoriaPorDefecto, null);
        }
        
        String categoriaOriginal = hecho.getCategoria().getDescripcion();
        String categoriaNormalizada = normalizarCategoria(categoriaOriginal);
        
        // Solo crear nuevo objeto si realmente cambió
        if (!categoriaOriginal.equals(categoriaNormalizada)) {
            Categoria nuevaCategoria = new Categoria(categoriaNormalizada);
            return HechoNormalizationUtils.actualizarHechoConCambios(hecho, null, nuevaCategoria, null);
        }
        
        return hecho; // No cambió, devolver el mismo objeto
    }
    
    
    private String normalizarCategoria(String categoria) {
        if (categoria == null || categoria.trim().isEmpty()) {
            return "Sin Categoría";
        }
        
        String categoriaLimpia = categoria.trim().toLowerCase();
        
        // Buscar en el mapeo directo
        String categoriaMapeada = mapeosCategorias.get(categoriaLimpia);
        if (categoriaMapeada != null) {
            return categoriaMapeada;
        }
        
        // Buscar por coincidencias parciales
        for (Map.Entry<String, String> entry : mapeosCategorias.entrySet()) {
            if (categoriaLimpia.contains(entry.getKey()) || entry.getKey().contains(categoriaLimpia)) {
                return entry.getValue();
            }
        }
        
        // Si no se encuentra mapeo, capitalizar la primera letra de cada palabra
        return capitalizarPalabras(categoria.trim());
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
    
    private void agregarMapeosProgramaticos() {
        // Mapeos adicionales que pueden ser necesarios en tiempo de ejecución
        // pero que no están en el archivo de configuración
        
        // Variaciones de acentos y mayúsculas que pueden no estar cubiertas
        Map<String, String> mapeosAdicionales = new HashMap<>();
        
        // Crear copias sin acentos de las categorías existentes
        for (Map.Entry<String, String> entry : new HashMap<>(mapeosCategorias).entrySet()) {
            String claveSinAcentos = removerAcentos(entry.getKey());
            if (!claveSinAcentos.equals(entry.getKey())) {
                mapeosAdicionales.put(claveSinAcentos, entry.getValue());
            }
        }
        
        mapeosCategorias.putAll(mapeosAdicionales);
    }
    
    private String removerAcentos(String texto) {
        return texto
                .replace("á", "a").replace("é", "e").replace("í", "i")
                .replace("ó", "o").replace("ú", "u").replace("ñ", "n")
                .replace("Á", "A").replace("É", "E").replace("Í", "I")
                .replace("Ó", "O").replace("Ú", "U").replace("Ñ", "N");
    }
}
*/