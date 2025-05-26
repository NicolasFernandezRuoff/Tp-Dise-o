package ar.edu.utn.frba.dds.metamapa.fuentes;

import ar.edu.utn.frba.dds.metamapa.DTOs.HechoOutputDTO;

import java.util.List;

public interface Fuente {
    List<HechoOutputDTO> obtenerHechos();
}//TODO, la cree para que colleccion no joda, hay que unificar todo cuando mergeemos