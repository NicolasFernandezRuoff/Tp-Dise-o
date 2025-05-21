package ar.edu.utn.frba.dds.metaMapa.Lector;

import ar.edu.utn.frba.dds.MetaMapa.exceptions.ArchivoInvalidoException;
import ar.edu.utn.frba.dds.MetaMapa.exceptions.ObjetoNoNuloException;
import ar.edu.utn.frba.dds.MetaMapa.fuentes.Fuente;
import ar.edu.utn.frba.dds.MetaMapa.hechos.Hecho;
import ar.edu.utn.frba.dds.MetaMapa.validadores.Validador;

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


