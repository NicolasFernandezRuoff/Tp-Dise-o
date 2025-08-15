package ar.edu.utn.frba.dds.metaMapa.controller;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoDTO;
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