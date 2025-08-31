package ar.edu.utn.frba.dds.metaMapa.controllers;


import ar.edu.utn.frba.dds.metaMapa.models.MapperEstatica.dto.HechoDTO;

import java.util.List;

public interface IEstaticaController {
    List<HechoDTO> obternerTodosHechosDeEstatica(String updateAt);
    List<HechoDTO> obternerHechosDestatica(Long id, String updateAt);
    String agregarPath(String path);
    String test();
}