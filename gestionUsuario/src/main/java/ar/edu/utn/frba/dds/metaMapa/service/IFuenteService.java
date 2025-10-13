package ar.edu.utn.frba.dds.metaMapa.service;

import ar.edu.utn.frba.dds.metaMapa.models.dto.FuenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.FuenteOutputAgregador;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface IFuenteService {
    Mono<Void> crearFuente(FuenteDTO fuenteDTO, MultipartFile archivo);
    Flux<FuenteOutputAgregador> obtenerTodasLasFuentes();
}
