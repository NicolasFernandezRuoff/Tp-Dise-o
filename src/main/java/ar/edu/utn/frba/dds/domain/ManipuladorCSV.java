package ar.edu.utn.frba.dds.domain;

import javax.swing.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class ManipuladorCSV {

    private BufferedReader lector;
    private String linea;
    private String partes[];
    private String patronLectura = ",(?=(?:[^\\\"]*\\\"[^\\\"]*\\\")*[^\\\"]*$)";

    public void leerArchivo(String nombreArchivo) {
        try {
            lector = new BufferedReader(new FileReader(nombreArchivo));
            setearColumnasCSV();
            while(!((linea = lector.readLine()) == null)){
                partes = linea.split(patronLectura);
                cargarHecho();
                partes = null;
            }
            lector.close();
            linea = null;
            partes = null;

        } catch (Exception e){
            JOptionPane.showMessageDialog(null, "Error al leer el archivo: " + nombreArchivo);
        }
    }


    private void cargarHecho(){
        Categoria categoria = new Categoria(partes[2]);
        Ubicacion ubicacion = new Ubicacion(partes[3], partes[4]);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        LocalDate fecha = LocalDate.parse(partes[5], formatter);

        Hecho hecho = new Hecho(partes[0], partes[1], ubicacion, fecha, categoria, OrigenHecho.DATASET);

    }

    private void setearColumnasCSV() throws IOException {
        linea = lector.readLine();
        partes = linea.split(patronLectura);

        for (int i = 0; i < partes.length; i++) {
            switch (partes[i]) {
                case "Titulo":

            }
        }

        linea = null;
    }
}
