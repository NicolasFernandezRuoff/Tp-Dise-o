package ar.edu.utn.frba.dds.domain.fuentes;

import ar.edu.utn.frba.dds.domain.exceptions.ArchivoInvalidoException;
import ar.edu.utn.frba.dds.domain.exceptions.CargaDeHechosException;
import ar.edu.utn.frba.dds.domain.hechos.Categoria;
import ar.edu.utn.frba.dds.domain.hechos.Hecho;
import ar.edu.utn.frba.dds.domain.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.domain.hechos.Ubicacion;
import ar.edu.utn.frba.dds.domain.fuentes.Lector.LectorArchivoStrategy;
import ar.edu.utn.frba.dds.domain.validadores.Validador;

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


