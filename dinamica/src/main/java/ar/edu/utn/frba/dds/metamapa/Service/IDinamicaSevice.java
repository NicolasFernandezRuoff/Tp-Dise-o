package ar.edu.utn.frba.dds.metamapa.Service;


import ar.edu.utn.frba.dds.metamapa.Models.DTOs.HechoInputDTO;
import ar.edu.utn.frba.dds.metamapa.Models.DTOs.HechoOutputDTO;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;


public interface IDinamicaSevice {

    Mono<List<HechoOutputDTO>> obtenerHechos(LocalDateTime fechaActualizacion);
    Mono<HechoOutputDTO> cargarHecho(HechoInputDTO hecho, List<FilePart> imagenes);
    Mono<HechoOutputDTO> obtenerHechosPorId(Integer idHechos);
    Mono<Void> generarSolicitud(HechoInputDTO hecho);
}
