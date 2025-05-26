package ar.edu.utn.frba.dds.metamapa.Models.entities.FuenteDinamica;

import ar.edu.utn.frba.dds.metamapa.DTOs.HechoOutputDTO;
import ar.edu.utn.frba.dds.metamapa.fuentes.Fuente;
import lombok.Getter;

import java.util.List;

// Probablemente la borremos por YAGNI
@Getter
public class FuenteDinamica implements Fuente {
//TODO, ver como solusionamos el tema de las collecciones (el metodo obtenerHechos())
    @Override
    public List<HechoOutputDTO> obtenerHechos() {
        return List.of();
    }
}
