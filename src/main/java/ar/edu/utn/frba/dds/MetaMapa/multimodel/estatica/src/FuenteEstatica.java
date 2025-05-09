package ar.edu.utn.frba.dds.MetaMapa.multimodel.estatica.src;

import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.exceptions.ArchivoInvalidoException;
import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.fuentes.Fuente;
import ar.edu.utn.frba.dds.MetaMapa.multimodel.estatica.src.Lector.LectorArchivoStrategy;
import ar.edu.utn.frba.dds.MetaMapa.multimodel.domain.src.validadores.Validador;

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


