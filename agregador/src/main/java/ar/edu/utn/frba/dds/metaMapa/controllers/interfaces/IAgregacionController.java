package ar.edu.utn.frba.dds.metaMapa.controllers.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.FuenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.HechoDTO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IAgregacionController {
    Mono<HechoDTO> saveHecho(@Valid @RequestBody HechoDTO hechoDTO);
    Mono<List<HechoDTO>> findById(@PathVariable String id);
    Mono<List<HechoDTO>> findAll();
    Mono<FuenteDTO> saveFuente(@Valid @RequestBody FuenteDTO fuenteDTO);

}