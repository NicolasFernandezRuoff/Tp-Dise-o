package ar.edu.utn.frba.dds.metaMapa.models.Lector;

import ar.edu.utn.frba.dds.MetaMapa.exceptions.ArchivoInvalidoException;
import ar.edu.utn.frba.dds.MetaMapa.fuentes.Fuente;
import ar.edu.utn.frba.dds.MetaMapa.validadores.Validador;
import ar.edu.utn.frba.dds.MetaMapa.fuentes.dtos.HechoOutputDTO;
import reactor.core.publisher.Mono;

import java.util.List;

public class FuenteEstatica implements Fuente {
    private final String dataset;
    private LectorArchivoStrategy lectorArchivo;
    //private List<Hecho> hechos;
    
    public FuenteEstatica(String dataset) throws ArchivoInvalidoException {
        Validador.esArchivoCsv(dataset);
        //hechos = new ArrayList<>();
        this.dataset = dataset;
    }

    public void setLector(LectorArchivoStrategy lectorArchivo) {
        this.lectorArchivo = lectorArchivo;
    }




    @Override
    public Mono<List<HechoOutputDTO>> obtenerHechos() {
        return this.cargarHechos();
    }

    public Mono<List<HechoOutputDTO>> cargarHechos() {
        return lectorArchivo.leerArchivo(dataset);
    }

//    @Override
//    public void cargarHechos() {
//        hechos = lectorArchivo.leerArchivo(dataset);
//    }

    

}


