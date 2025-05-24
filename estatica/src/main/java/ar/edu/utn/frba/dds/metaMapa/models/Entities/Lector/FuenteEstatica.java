package ar.edu.utn.frba.dds.metaMapa.models.Entities.Lector;

import ar.edu.utn.frba.dds.MetaMapa.exceptions.ArchivoInvalidoException;
import ar.edu.utn.frba.dds.MetaMapa.fuentes.Fuente;
import ar.edu.utn.frba.dds.MetaMapa.validadores.Validador;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoOutputDTO;

import java.util.List;

public class FuenteEstatica implements Fuente {
    private final String dataset;
    private LectorArchivoStrategy lectorArchivo;
    private Integer idFuente;
    //private List<Hecho> hechos;
    
    public FuenteEstatica(String dataset, Integer idFuente) throws ArchivoInvalidoException {
        Validador.esArchivoCsv(dataset);
        //hechos = new ArrayList<>();
        this.idFuente = idFuente;
        this.dataset = dataset;
    }

    public void setLector(LectorArchivoStrategy lectorArchivo) {
        this.lectorArchivo = lectorArchivo;
    }




    public List<HechoOutputDTO> obtenerHechos() {
        return lectorArchivo.leerArchivo(dataset, idFuente);
    }

//    @Override
//    public void cargarHechos() {
//        hechos = lectorArchivo.leerArchivo(dataset);
//    }

    

}


