package ar.edu.utn.frba.dds.metaMapa.service;

import ar.edu.utn.frba.dds.metaMapa.models.dto.FiltrosAgregadorDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.FiltrosDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.HechoInputDTO;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IHechoService {
    Mono<Void> guardarHecho(HechoInputDTO hecho, List<MultipartFile> fotos, Long idUsuario);
    Flux<HechoInputDTO> solicitarHechosPorIdColeccion(Long idColeccion, FiltrosAgregadorDTO filtrosDTO);
    Mono<HechoInputDTO> conseguirHechoPorColeccion(Long idHcho);
}
