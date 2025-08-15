package ar.edu.utn.frba.dds.metaMapa.adapters;

import ar.edu.utn.frba.dds.metaMapa.dtos.externos.APIResponse;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;

import java.util.List;

public interface IAPIAdapter {
    List<Hecho> adapterGetHechosAPI(APIResponse response, Long idFuente);
}
