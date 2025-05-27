package ar.edu.utn.frba.dds.metaMapa.models.entities.lector;

import ar.edu.utn.frba.dds.metaMapa.dtos.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.exceptions.ArchivoInvalidoException;
import ar.edu.utn.frba.dds.metaMapa.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.validadores.Validador;


import java.util.List;

public class FuenteEstatica implements Fuente {
    private final String dataset;
    private LectorArchivoStrategy lectorArchivo;
    private Integer idFuente;
    
    public FuenteEstatica(String dataset, Integer idFuente) throws ArchivoInvalidoException {
        Validador.esArchivoCsv(dataset);
        this.idFuente = idFuente;
        this.dataset = dataset;
    }

    public void setLector(LectorArchivoStrategy lectorArchivo) {
        this.lectorArchivo = lectorArchivo;
    }

    public List<HechoOutputDTO> obtenerHechos() {
        return lectorArchivo.leerArchivo(dataset, idFuente);
    }

    

}


