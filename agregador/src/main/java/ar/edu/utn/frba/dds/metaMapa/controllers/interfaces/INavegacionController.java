package ar.edu.utn.frba.dds.metaMapa.controllers.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.ModoNavegacion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.FiltrosDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.HechoDTO;
import org.springframework.web.bind.annotation.PathVariable;
import reactor.core.publisher.Mono;

import java.util.List;

public interface INavegacionController {

    Mono<List<HechoDTO>> findHechosIrrestrictos(@PathVariable String coleccionId,
                                                FiltrosDTO filtrosDTO);

    Mono<List<HechoDTO>> findHechosConsensuados(@PathVariable String coleccionId,
                                                FiltrosDTO filtrosDTO);
}
