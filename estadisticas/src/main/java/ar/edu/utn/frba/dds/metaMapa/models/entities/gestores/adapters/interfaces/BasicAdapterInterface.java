package ar.edu.utn.frba.dds.metaMapa.models.entities.gestores.adapters.interfaces;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;


public interface BasicAdapterInterface {

    String PROPERTIES_FILE = "application.properties"; // el archivo real
    String PROPERTY = "agregacion.api-url";
    default String loadBaseUrl(String PROPERTY) {
        System.out.println("Property: " + PROPERTY);
        Properties props = new Properties();
        try (InputStream input = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream(PROPERTIES_FILE)) {
            if (input == null) {
                throw new RuntimeException("No se encontró " + PROPERTIES_FILE + " en el classpath.");
            }
            props.load(input);
            String url = props.getProperty(PROPERTY);
            if (url == null) {
                throw new RuntimeException("No se encontró la propiedad '" + PROPERTY + "' en " + PROPERTIES_FILE);
            }
            return url;
        } catch (IOException e) {
            throw new RuntimeException("Error leyendo " + PROPERTIES_FILE, e);
        }
    }
}
