<<<<<<< HEAD:gestionUsuario/src/main/java/ar/edu/utn/frba/dds/metaMapa/service/IHechoService.java
package ar.edu.utn.frba.dds.metaMapa.service;

import ar.edu.utn.frba.dds.metaMapa.models.dto.FiltrosAgregadorDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.HechoOutputDTO;
=======
package ar.edu.utn.frba.dds.metaMapa.service.interfaces;
/*
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.FiltrosAgregadorDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.HechoInputDTO;
>>>>>>> Entrega_05:frontend/src/main/java/ar/edu/utn/frba/dds/metaMapa/service/interfaces/IHechoService.java
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IHechoService {
    Mono<Void> guardarHecho(HechoInputDTO hecho, List<MultipartFile> fotos, Long idUsuario);
    Flux<HechoInputDTO> solicitarHechosPorIdColeccion(Long idColeccion, FiltrosAgregadorDTO filtrosDTO);
    Mono<HechoOutputDTO> conseguirHechoPorColeccion(Long idHcho);
    Flux<HechoOutputDTO> obtenerHechosPorContribuyente(Long idContribuyente);
    Mono<HechoOutputDTO> obtenerHechoPorId(Long idHecho);
    Mono<Void> actualizarHecho(Long idHecho, HechoInputDTO hechoActualizado, List<MultipartFile> fotos);
}


 */