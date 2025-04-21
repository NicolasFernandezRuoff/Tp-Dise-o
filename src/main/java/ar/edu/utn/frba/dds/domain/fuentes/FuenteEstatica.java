package ar.edu.utn.frba.dds.domain.fuentes;

import ar.edu.utn.frba.dds.domain.hechos.Categoria;
import ar.edu.utn.frba.dds.domain.hechos.Hecho;
import ar.edu.utn.frba.dds.domain.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.domain.hechos.Ubicacion;
import com.opencsv.bean.CsvToBeanBuilder;

import javax.swing.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class FuenteEstatica extends Fuente {
    private List<String> datasets;
    private String patronLectura = ",(?=(?:[^\\\"]*\\\"[^\\\"]*\\\")*[^\\\"]*$)";
    private String[] partes;
    private String linea;
    private BufferedReader reader;

    public FuenteEstatica() {
        datasets = new ArrayList<>();
    }

    public void agregarDataset(String archivo) {
        datasets.add(archivo);
    }

    @Override
    public List<Hecho> obtenerHechos() {
        List<Hecho> hechos = new ArrayList<>();

        for (String archivo : datasets) {
            try {
                reader = new BufferedReader(new FileReader(archivo));
                reader.readLine(); // Ignoramos primera linea donde aprarecen los campos
                while (!((linea = reader.readLine()) == null)) {
                    Hecho hecho = crearHecho();
                    if(!hechosEliminados.contains(hecho.getTitulo())) {
                        hechos.add(hecho);
                    }
                }
                reader.close();
                linea = null;
                partes = null;
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, e);
            }
        }
        return hechos;
    }

    private Hecho crearHecho() {
        final int posTitulo = 0;
        final int posDescripcion = 1;
        final int posCategoria = 2;
        final int posLatitud = 3;
        final int posLongitud = 4;
        final int posFecha = 5;
        partes = linea.split(patronLectura);

        Categoria categoria = new Categoria(partes[posCategoria]);
        Ubicacion ubicacion = new Ubicacion(partes[posLatitud], partes[posLongitud]);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        LocalDate fecha = LocalDate.parse(partes[posFecha], formatter);

        Hecho hecho = new Hecho(partes[posTitulo], partes[posDescripcion], ubicacion, fecha, categoria, OrigenHecho.DATASET, this);
        return hecho;
    }

}


