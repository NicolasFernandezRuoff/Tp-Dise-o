package Lector;

import src.exceptions.ArchivoInvalidoException;
import src.fuentes.Fuente;
import Lector.LectorArchivoStrategy;
import src.validadores.Validador;

import java.util.ArrayList;

public class FuenteEstatica extends Fuente {
    private final String dataset;
    private LectorArchivoStrategy lectorArchivo;

    public FuenteEstatica(String dataset) throws ArchivoInvalidoException {
        Validador.esArchivoCsv(dataset);
        hechos = new ArrayList<>();
        this.dataset = dataset;
    }

    public void setLector(LectorArchivoStrategy lectorArchivo) {
        this.lectorArchivo = lectorArchivo;
    }

    @Override
    public void cargarHechos() {
        hechos = lectorArchivo.leerArchivo(dataset);
    }

}


