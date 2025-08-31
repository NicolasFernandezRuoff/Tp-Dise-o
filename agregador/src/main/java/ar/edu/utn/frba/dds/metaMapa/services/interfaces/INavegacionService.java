package ar.edu.utn.frba.dds.metaMapa.services.interfaces;

import java.util.List;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.FiltrosDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.HechoDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface INavegacionService {

    Flux<HechoDTO> findHechosConsensuados(String idColeccion, FiltrosDTO filtros);

    Flux<HechoDTO> findHechosIrrestrictos(String idColeccion, FiltrosDTO filtros);

}