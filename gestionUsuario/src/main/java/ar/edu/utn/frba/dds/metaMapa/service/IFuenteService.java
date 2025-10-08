package ar.edu.utn.frba.dds.metaMapa.service;

import ar.edu.utn.frba.dds.metaMapa.models.dto.FuenteDTO;
import org.springframework.http.codec.multipart.FilePart;
import reactor.core.publisher.Mono;

public interface IFuenteService {
    Mono<Void> crearFuente(FuenteDTO fuenteDTO, FilePart archivo);
}
