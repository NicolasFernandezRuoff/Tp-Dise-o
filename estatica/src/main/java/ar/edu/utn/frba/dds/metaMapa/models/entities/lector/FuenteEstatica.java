package ar.edu.utn.frba.dds.metaMapa.models.entities.lector;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.ArchivoInvalidoException;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.validaciones;


import java.util.List;

public class FuenteEstatica {
    private final String dataset; // ToDo
    private LectorArchivoStrategy lectorArchivo;
    private Long idFuente;
    
    public FuenteEstatica(String dataset, Long idFuente) throws ArchivoInvalidoException {
        validaciones.esArchivoCsv(dataset);
        this.idFuente = idFuente;
        this.dataset = dataset;
    }

    public void setLector(LectorArchivoStrategy lectorArchivo) {
        this.lectorArchivo = lectorArchivo;
    }

    public List<Hecho> obtenerHechos() {
        return lectorArchivo.leerArchivo(dataset, idFuente);
    }

    

}


