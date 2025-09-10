package ar.edu.utn.frba.dds.metaMapa.models.entities.lector;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.ArchivoInvalidoException;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.validaciones;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


import java.util.List;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class FuenteEstatica {


    private Long id;


    private String path;


    private LectorArchivoStrategy lectorArchivo;

    public FuenteEstatica(Long id, String path) {
        this.id = id;
        this.path = path;
    }


    public void setLector(LectorArchivoStrategy lectorArchivo) {
        this.lectorArchivo = lectorArchivo;
    }

    public List<Hecho> obtenerHechos() {
        return lectorArchivo.leerArchivo(path, id);
    }

    

}


