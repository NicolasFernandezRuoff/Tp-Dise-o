package ar.edu.utn.frba.dds.metaMapa.controllers;


import ar.edu.utn.frba.dds.metaMapa.models.MapperEstatica.dto.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.utils.Path;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IEstaticaController {
    List<HechoDTO> obternerTodosHechosDeEstatica(String updateAt);
    List<HechoDTO> obternerHechosDestatica(Long id, String updateAt);
    Mono<String> agregarPath(Path pathIn);
    String test();
}