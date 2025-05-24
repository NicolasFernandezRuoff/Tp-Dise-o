package ar.edu.utn.frba.dds.metaMapa.models.Entities.Lector;

import ar.edu.utn.frba.dds.metaMapa.models.Entities.erroresPersonalizados.Archivo404;
import ar.edu.utn.frba.dds.metaMapa.models.Entities.erroresPersonalizados.FormatoInvalido400;
import ar.edu.utn.frba.dds.metaMapa.models.Entities.erroresPersonalizados.Lectura500;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.Entities.FactoryHecho.FactoryHecho;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class LectorCsvStrategy implements LectorArchivoStrategy {
    private final String PATRON_LECTURA = ",(?=(?:[^\\\"]*\\\"[^\\\"]*\\\")*[^\\\"]*$)";

    @Override
    public List<HechoOutputDTO> leerArchivo(String rutaArchivo, Integer idFuente) {
        List<HechoOutputDTO> hechos = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(rutaArchivo))) {
            reader.readLine(); // Saltear encabezado

            String linea;
            while ((linea = reader.readLine()) != null) {
                String[] columnas = linea.split(PATRON_LECTURA);

                try {
                    HechoOutputDTO hecho = FactoryHecho.crearHecho(columnas, idFuente);
                    hechos.add(hecho);
                } catch (Exception e) {
                    throw new FormatoInvalido400("Error de formato en una línea del archivo CSV: " + linea, e);
                }
            }
        } catch (java.io.FileNotFoundException e) {
            throw new Archivo404("No se encontró el archivo: " + rutaArchivo, e);
        } catch (FormatoInvalido400 e) {
            throw e;
        } catch (IOException e) {
            throw new Lectura500("Error al leer el archivo: " + rutaArchivo, e);
        } catch (Exception e) {
            throw new Lectura500("Error inesperado al procesar el archivo", (IOException) e);
        }

        return hechos;
    }
}