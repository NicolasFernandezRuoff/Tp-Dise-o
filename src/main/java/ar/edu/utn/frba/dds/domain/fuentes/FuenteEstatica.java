package ar.edu.utn.frba.dds.domain.fuentes;

import ar.edu.utn.frba.dds.domain.hechos.Categoria;
import ar.edu.utn.frba.dds.domain.hechos.Hecho;
import ar.edu.utn.frba.dds.domain.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.domain.hechos.Ubicacion;
import ar.edu.utn.frba.dds.domain.validadores.Validador;
import com.opencsv.bean.CsvToBeanBuilder;

import javax.swing.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class FuenteEstatica extends Fuente {
    private final String dataset;
    private final String patronLectura = ",(?=(?:[^\\\"]*\\\"[^\\\"]*\\\")*[^\\\"]*$)";
    private String[] partes;
    private String linea;
    private BufferedReader reader;

    public FuenteEstatica(String dataset) {
        Validador.esArchivoCsv(dataset);
        hechos = new ArrayList<>();
        this.dataset = dataset;
        this.cargarHechos();
    }

    @Override
    public void cargarHechos() {
            try {
                reader = new BufferedReader(new FileReader(dataset));
                reader.readLine(); // Ignoramos primera linea donde aprarecen los campos
                while (!((linea = reader.readLine()) == null)) {
                    agregarHecho();
                }
                reader.close();
                linea = null;
                partes = null;
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, e);
            }
    }

    private void agregarHecho() {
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

        Hecho hecho = Hecho.builder()
                .titulo(partes[posTitulo])
                .descripcion(partes[posDescripcion])
                .ubicacion(ubicacion)
                .fechaAcontecimiento(fecha)
                .categoria(categoria)
                .origen(OrigenHecho.ESTATICA)
                .build();

        hechos.add(hecho);

    }

}


