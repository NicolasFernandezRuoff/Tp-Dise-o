package ar.edu.utn.frba.dds.metamapa.Service;


import ar.edu.utn.frba.dds.metamapa.Models.DTOs.HechoInputDTO;
import ar.edu.utn.frba.dds.metamapa.Models.DTOs.HechoOutputDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Mono;

import java.util.List;


public interface IDinamicaSevice {

    Mono<List<HechoOutputDTO>> obtenerHechos();
    Mono<HechoOutputDTO> cargarHecho(HechoInputDTO hecho, List<MultipartFile> imagenes);
}
