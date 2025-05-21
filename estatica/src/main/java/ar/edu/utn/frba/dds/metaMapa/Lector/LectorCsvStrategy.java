package ar.edu.utn.frba.dds.metaMapa.Lector;

import ar.edu.utn.frba.dds.metaMapa.FactoryHecho.FactoryHecho;
import ar.edu.utn.frba.dds.MetaMapa.hechos.Hecho;

import javax.swing.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

public class LectorCsvStrategy implements LectorArchivoStrategy {
    private final String patronLectura = ",(?=(?:[^\\\"]*\\\"[^\\\"]*\\\")*[^\\\"]*$)";
    private String[] partes;
    private String linea;
    private BufferedReader reader;

    @Override
    public List<Hecho> leerArchivo(String dataset) {
        List<Hecho> hechos = new ArrayList<>();
        try {
            reader = new BufferedReader(new FileReader(dataset));
            reader.readLine(); // Ignoramos primera linea donde aprarecen los campos
            while ((linea = reader.readLine()) != null) {
                partes = linea.split(patronLectura);
                Hecho hecho = FactoryHecho.crearHecho(partes);
                hechos.add(hecho);
            }
            reader.close();
            linea = null;
            partes = null;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e);
        }
        return hechos;
    }
}