package ar.edu.utn.frba.dds.metaMapa.models.entities.lector;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.ArchivoInvalidoException;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.validaciones;
import lombok.Getter;


import java.util.List;

@Getter
public class FuenteEstatica {
    private final String path;
    private LectorArchivoStrategy lectorArchivo;
    private Long idFuente;
    
    public FuenteEstatica(String path, Long idFuente) throws ArchivoInvalidoException {
        validaciones.esArchivoCsv(path);
        this.idFuente = idFuente;
        this.path = path;
    }

    public void setLector(LectorArchivoStrategy lectorArchivo) {
        this.lectorArchivo = lectorArchivo;
    }

    public List<Hecho> obtenerHechos() {
        return lectorArchivo.leerArchivo(path, idFuente);
    }

    

}


