package ar.edu.utn.frba.dds.metamapa.Models.fuenteAgregadora;


import ar.edu.utn.frba.dds.metamapa.DTOs.HechoOutputDTO;
import ar.edu.utn.frba.dds.metamapa.fuentes.Fuente;

import java.util.List;

public class FuenteAgregadora implements Fuente {


    @Override
    public List<HechoOutputDTO> obtenerHechos() {
        return List.of();
    }
}