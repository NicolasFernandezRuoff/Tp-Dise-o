package ar.edu.utn.frba.dds.metaMapa.models.utils;

import ar.edu.utn.frba.dds.metaMapa.models.entities.lector.TipoLector;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Path {
    private String path;
    private TipoLector tipoLector;

}
