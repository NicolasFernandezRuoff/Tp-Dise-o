package ar.edu.utn.frba.dds.metaMapa.models.Entities.Lector;

import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.Entities.FactoryHecho.FactoryHecho;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class LectorCsvStrategy implements LectorArchivoStrategy {
    private final String patronLectura = ",(?=(?:[^\\\"]*\\\"[^\\\"]*\\\")*[^\\\"]*$)";
    private String[] partes;
    private String linea;
    private BufferedReader reader;

    @Override
    public List<HechoOutputDTO> leerArchivo(String dataset, Integer idFuente) {
        System.out.println(dataset);
        List<HechoOutputDTO> hechos = new ArrayList<>();
        System.out.println(idFuente);
        try {
            reader = new BufferedReader(new FileReader(dataset));
            System.out.println(reader);
            reader.readLine(); // Ignoramos primera linea donde aprarecen los campos
            while ((linea = reader.readLine()) != null) {
                System.out.println("Línea: " + linea);
                partes = linea.split(patronLectura);
                System.out.println("Partes: " + Arrays.toString(partes));
                HechoOutputDTO hecho = FactoryHecho.crearHecho(partes, idFuente);
                System.out.println(hecho);
                hechos.add(hecho);
            }
            reader.close();
            linea = null;
            partes = null;
        } catch (Exception e) {
            System.out.println("Error leyendo el archivo: " + e.getMessage());
            throw new RuntimeException("No se pudo leer el archivo", e);
        }
        return hechos;
    }
}