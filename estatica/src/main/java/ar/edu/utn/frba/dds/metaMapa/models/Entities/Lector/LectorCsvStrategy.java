package ar.edu.utn.frba.dds.metaMapa.models.Entities.Lector;

import ar.edu.utn.frba.dds.MetaMapa.DTOs.HechoOutputDTO;
import ar.edu.utn.frba.dds.MetaMapa.exceptions.ErrorHandler.Errores.Error404;
import ar.edu.utn.frba.dds.MetaMapa.exceptions.ErrorHandler.Errores.Error500;
import ar.edu.utn.frba.dds.metaMapa.models.Entities.FactoryHecho.FactoryHecho;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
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
                    throw new Error404("Error de formato en una línea del archivo CSV: " + linea);
                }
            }
        } catch (java.io.FileNotFoundException e) {
            throw new Error404("No se encontró el archivo: " + rutaArchivo);
        } catch (Error e) {
            throw e;
        } catch (IOException e) {
            throw new Error500("Error al leer el archivo: " + rutaArchivo);
        } catch (Exception e) {
            throw new Error500("Error inesperado al procesar el archivo");
        }

        return hechos;
    }
}