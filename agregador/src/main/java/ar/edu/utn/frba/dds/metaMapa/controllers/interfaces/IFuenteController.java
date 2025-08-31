package ar.edu.utn.frba.dds.metaMapa.controllers.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.FuenteDTO;
import org.springframework.web.bind.annotation.PathVariable;
import reactor.core.publisher.Mono;

public interface IFuenteController {
    Mono<FuenteDTO> save(FuenteDTO f);
    Mono<Void> delete(@PathVariable Long id);
    Mono<FuenteDTO> findByFuenteHashCode(@PathVariable Long id);
}
