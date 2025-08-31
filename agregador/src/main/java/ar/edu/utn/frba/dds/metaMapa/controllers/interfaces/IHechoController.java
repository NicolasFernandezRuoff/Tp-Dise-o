package ar.edu.utn.frba.dds.metaMapa.controllers.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.HechoDTO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.RequestBody;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IHechoController {

    Mono<HechoDTO> saveHecho(@Valid @RequestBody HechoDTO hechoDTO);
    Mono<List<HechoDTO>> findAll();
}
