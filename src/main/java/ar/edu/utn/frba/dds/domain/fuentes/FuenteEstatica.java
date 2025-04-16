package ar.edu.utn.frba.dds.domain.fuentes;

import ar.edu.utn.frba.dds.domain.hechos.Hecho;
import com.opencsv.bean.CsvToBeanBuilder;

import javax.swing.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

public class FuenteEstatica implements Fuente {
    private List<String> datasets;

    public FuenteEstatica() {
        datasets = new ArrayList<>();
    }

    public void agregarDataset(String archivo) {
        datasets.add(archivo);
    }

    @Override
    public List<Hecho> obtenerHechos() {
        List<Hecho> hechos = new ArrayList<>();
        for(int i = 0 ; i < datasets.size() ; i++) {
            String archivo = datasets.get(i);
            try(BufferedReader reader = new BufferedReader(new FileReader(archivo))) {
                hechos = new CsvToBeanBuilder<Hecho>(reader)
                        .withType(Hecho.class)
                        .build()
                        .stream()
                        .toList();
                //beans.forEach(hecho -> hecho.m());
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, e);
            }
        }
        return hechos;
    }


}