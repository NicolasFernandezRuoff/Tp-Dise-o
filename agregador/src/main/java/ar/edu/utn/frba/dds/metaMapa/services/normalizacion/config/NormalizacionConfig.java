package ar.edu.utn.frba.dds.metaMapa.services.normalizacion.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Configuración para el sistema de normalización de hechos.
 * Carga los archivos de mapeo de categorías y ubicaciones.
 */
@Configuration
public class NormalizacionConfig {
    
    @Value("classpath:normalizacion/mapeo-categorias.properties")
    private Resource mapeoCategorias;
    
    
    @Value("classpath:normalizacion/mapeo-provincias.properties")
    private Resource mapeoProvincias;
    
    @Value("classpath:normalizacion/mapeo-municipios.properties")
    private Resource mapeoMunicipios;
    
    @Value("classpath:normalizacion/mapeo-paises.properties")
    private Resource mapeoPaises;
    
    @Bean(name = "mapeosCategoriasConfig")
    public Map<String, String> cargarMapeosCategorias() {
        return cargarPropiedades(mapeoCategorias, "categoria.");
    }
    
    
    @Bean(name = "mapeosProvinciasConfig")
    public Map<String, String> cargarMapeosProvincias() {
        return cargarPropiedades(mapeoProvincias, "provincia.");
    }
    
    @Bean(name = "mapeosMunicipiosConfig")
    public Map<String, String> cargarMapeosMunicipios() {
        return cargarPropiedades(mapeoMunicipios, "municipio.");
    }
    
    @Bean(name = "mapeosPaisesConfig")
    public Map<String, String> cargarMapeosPaises() {
        return cargarPropiedades(mapeoPaises, "pais.");
    }
    
    private Map<String, String> cargarPropiedades(Resource resource, String prefijo) {
        Map<String, String> mapeos = new HashMap<>();
        
        try (InputStream inputStream = resource.getInputStream()) {
            Properties properties = new Properties();
            properties.load(inputStream);
            
            for (String key : properties.stringPropertyNames()) {
                if (key.startsWith(prefijo)) {
                    String claveLimpia = key.substring(prefijo.length()).replace(".", " ");
                    mapeos.put(claveLimpia.toLowerCase(), properties.getProperty(key));
                }
            }
            
        } catch (IOException e) {
            System.err.println("Error al cargar archivo de configuración: " + resource.getFilename());
            e.printStackTrace();
        }
        
        return mapeos;
    }
}
