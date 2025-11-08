package ar.edu.utn.frba.dds.metaMapa.controllers.fixes;

import ar.edu.utn.frba.dds.metaMapa.models.dto.FiltroColeccionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionAgregacion;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.ColeccionDTO;
import org.springframework.ui.Model;
import reactor.core.publisher.Mono;

public interface IColeccionController {
    Mono<String> verUnaColeccion(Long idColeccion, FiltroColeccionDTO filtros, Model model);
    Mono<String> crear(ColeccionDTO nuevaColeccion);
    Mono<String> formCreacion(Model model);
}
