package Lector;

import exceptions.ArchivoInvalidoException;
import exceptions.ObjetoNoNuloException;
import fuentes.Fuente;
import hechos.Hecho;
import validadores.Validador;

import java.util.ArrayList;
import java.util.List;

public class FuenteEstatica implements Fuente {
    private final String dataset;
    private LectorArchivoStrategy lectorArchivo;
    private List<Hecho> hechos;
    
    public FuenteEstatica(String dataset) throws ArchivoInvalidoException {
        Validador.esArchivoCsv(dataset);
        hechos = new ArrayList<>();
        this.dataset = dataset;
    }

    public void setLector(LectorArchivoStrategy lectorArchivo) {
        this.lectorArchivo = lectorArchivo;
    }

    @Override
    public List<Hecho> obtenerHechos() {
        return List.of();
    }

    @Override
    public void cargarHechos() {
        hechos = lectorArchivo.leerArchivo(dataset);
    }

    

}


