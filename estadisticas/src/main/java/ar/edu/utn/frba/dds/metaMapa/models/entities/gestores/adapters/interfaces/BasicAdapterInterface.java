package ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.interfaces;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public interface BasicAdapterInterface {

    // Definimos la cte del archivo de propiedades
    String PROPERTIES_FILE = "/application.properties";

    default String loadBaseUrl(String propertyName) {
        Properties props = new Properties();
        try (InputStream input = getClass().getResourceAsStream(PROPERTIES_FILE)) {
            if (input == null) {
                throw new RuntimeException("No se encontró " + PROPERTIES_FILE + " en el classpath.");
            }
            props.load(input);
            String url = props.getProperty(propertyName);
            if (url == null) {
                throw new RuntimeException("No se encontró la propiedad '" + propertyName + "' en " + PROPERTIES_FILE);
            }
            return url;
        } catch (IOException e) {
            throw new RuntimeException("Error leyendo " + PROPERTIES_FILE, e);
        }
    }
}
