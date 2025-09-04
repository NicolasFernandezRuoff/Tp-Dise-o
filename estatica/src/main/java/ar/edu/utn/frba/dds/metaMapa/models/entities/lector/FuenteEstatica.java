package ar.edu.utn.frba.dds.metaMapa.models.entities.lector;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.ArchivoInvalidoException;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.validaciones;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


import java.util.List;

@Getter
@Entity
@Table(name = "Fuente_estatica")
@NoArgsConstructor
@AllArgsConstructor
public class FuenteEstatica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "path", nullable = false)
    private String path;

    @Column(name = "tipo_lector", nullable = false)
    @Enumerated(EnumType.STRING)
    private TipoLector tipoLector; // Para ayudar al ORM

    @Transient
    private LectorArchivoStrategy lectorArchivo;

    public FuenteEstatica(String path, TipoLector tipoLector) throws ArchivoInvalidoException {
        validaciones.esArchivoCsv(path);
        this.path = path;
        this.tipoLector = tipoLector;
    }

    public void inicializarLector() {
        switch (tipoLector) {
            case CSV -> this.lectorArchivo = new LectorCsvStrategy();
        }
    }

    public void setLector(LectorArchivoStrategy lectorArchivo) {
        this.lectorArchivo = lectorArchivo;
    }

    public List<Hecho> obtenerHechos() {
        if (lectorArchivo == null) inicializarLector();
        return lectorArchivo.leerArchivo(path, id);
    }

}


