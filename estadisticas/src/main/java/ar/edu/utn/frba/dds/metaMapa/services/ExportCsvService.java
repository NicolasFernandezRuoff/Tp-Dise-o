package ar.edu.utn.frba.dds.metaMapa.services;

import com.opencsv.bean.StatefulBeanToCsv;
import com.opencsv.bean.StatefulBeanToCsvBuilder;
import com.opencsv.exceptions.CsvDataTypeMismatchException;
import com.opencsv.exceptions.CsvRequiredFieldEmptyException;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Writer;
import java.util.List;

@Service
public class ExportCsvService {

    // Devuelve un archivo dinamico de cualquier tipo de estadistica
    // la lista de datos es que filas de la tabla estadistica guardawremos
    public <T> File exportar(List<T> datos) {
        try {
            // Genera un archivo temporal para la descarga
            File archivo = File.createTempFile("estadisticas", ".csv");
            try (Writer writer = new FileWriter(archivo)) {

                StatefulBeanToCsv<T> beanToCsv = new StatefulBeanToCsvBuilder<T>(writer)
                        .withApplyQuotesToAll(true)
                        //.withIgnoreField() si queremos excluir un campo en comun como el id podemos usar esto
                        .build();

                beanToCsv.write(datos);
            }
            return archivo;

        } catch (IOException | CsvDataTypeMismatchException | CsvRequiredFieldEmptyException e) {
            throw new RuntimeException("Error al exportar CSV", e);
        }
    }
}