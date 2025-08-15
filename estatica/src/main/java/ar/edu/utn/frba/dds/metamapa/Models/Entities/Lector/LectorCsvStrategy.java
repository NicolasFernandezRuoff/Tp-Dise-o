package ar.edu.utn.frba.dds.metaMapa.models.entities.lector;

import ar.edu.utn.frba.dds.metaMapa.models.entities.factoryHecho.FactoryHecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.RecursoNoEnocontrado;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.ErrorDeLectura;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class LectorCsvStrategy implements LectorArchivoStrategy {
    private final String PATRON_LECTURA = ",(?=(?:[^\\\"]*\\\"[^\\\"]*\\\")*[^\\\"]*$)";

    @Override
    public List<Hecho> leerArchivo(String rutaArchivo, Long idFuente) {
        List<Hecho> hechos = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(rutaArchivo))) {
            reader.readLine(); // Saltear encabezado

            String linea;
            while ((linea = reader.readLine()) != null) {
                String[] columnas = linea.split(PATRON_LECTURA);

                try {
                    Hecho hecho = FactoryHecho.crearHecho(columnas, idFuente);
                    hechos.add(hecho);
                } catch (Exception e) {
                    throw new RecursoNoEnocontrado("Error de formato en una línea del archivo CSV: " + linea);
                }
            }
        } catch (java.io.FileNotFoundException e) {
            throw new RecursoNoEnocontrado("No se encontró el archivo: " + rutaArchivo);
        } catch (Error e) {
            throw e;
        } catch (IOException e) {
            throw new ErrorDeLectura("Error al leer el archivo: " + rutaArchivo);
        } catch (Exception e) {
            throw new ErrorDeLectura("Error inesperado al procesar el archivo");
        }

        return hechos;
    }
}