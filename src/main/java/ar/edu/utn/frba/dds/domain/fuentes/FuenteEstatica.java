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

public class FuenteEstatica implements Fuente {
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
            try  {
                reader = new BufferedReader(new FileReader(archivo));
                reader.readLine(); // Ignoramos primera linea donde aprarecen los campos
                while (!((linea = reader.readLine()) == null)) {
                    cargarHecho(hechos);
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

    private void cargarHecho(List<Hecho> hechos) {
        partes = linea.split(patronLectura);

        Categoria categoria = new Categoria(partes[2]);
        Ubicacion ubicacion = new Ubicacion(partes[3], partes[4]);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        LocalDate fecha = LocalDate.parse(partes[5], formatter);

        Hecho hecho = new Hecho(partes[0], partes[1], ubicacion, fecha, categoria, OrigenHecho.DATASET);
        hechos.add(hecho);
    }
}