package ar.edu.utn.frba.dds.metaMapa.models.spam;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public class CorpusLoader {

    public static List<String> cargarCorpus(String path) {
        try {
            String contenido = Files.readString(Paths.get(path));
            return List.of(contenido.split("---")); // separador entre textos
        } catch (IOException e) {
            throw new RuntimeException("Error al leer el corpus: " + e.getMessage(), e);
        }
    }
}
