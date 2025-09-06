package ar.edu.utn.frba.dds.metaMapa.controllers;


import ar.edu.utn.frba.dds.metaMapa.models.MapperEstatica.dto.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.lector.TipoLector;
import ar.edu.utn.frba.dds.metaMapa.models.utils.Path;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IEstaticaController {
    List<HechoDTO> obternerTodosHechosDeEstatica(String updateAt);
    List<HechoDTO> obternerHechosDestatica(Long id, String updateAt);
    Mono<String> agregarPath(FilePart file, String tipoLector);
    String test();
}