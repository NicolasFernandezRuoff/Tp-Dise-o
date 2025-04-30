package ar.edu.utn.frba.dds.domain.fuentes;

import ar.edu.utn.frba.dds.domain.fuentes.Lector.LectorArchivoStrategy;
import ar.edu.utn.frba.dds.domain.validadores.Validador;

import java.util.ArrayList;

public class FuenteEstatica extends Fuente {
    private final String dataset;
    private LectorArchivoStrategy lectorArchivo;

    public FuenteEstatica(String dataset) {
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


