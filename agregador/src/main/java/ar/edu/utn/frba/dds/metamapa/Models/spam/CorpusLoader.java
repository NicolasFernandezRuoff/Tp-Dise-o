package ar.edu.utn.frba.dds.metaMapa.models.spam;

import javax.sound.midi.SysexMessage;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.List;
import java.util.stream.Collectors;

public class CorpusLoader {

    public static List<String> leerCorpus(String nombreArchivo) throws IOException {
        InputStream is = CorpusLoader.class.getClassLoader().getResourceAsStream(nombreArchivo);
        if (is == null) {
            throw new IOException("No se encontró el archivo: " + nombreArchivo);
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
            return reader.lines().collect(Collectors.toList());
        }
    }
}