package ar.edu.utn.frba.dds.MetaMapa.fuentes;

import ar.edu.utn.frba.dds.MetaMapa.DTOs.HechoOutputDTO;

import java.util.List;

public interface Fuente {
    List<HechoOutputDTO> obtenerHechos();
}//TODO, la cree para que colleccion no joda, hay que unificar todo cuando mergeemos