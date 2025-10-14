package ar.edu.utn.frba.dds.metaMapa.services.port;

import ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs.HechoDTO;
import reactor.core.publisher.Mono;

public interface AgregacionPort {
    void enviarHecho(HechoDTO hecho);
    Mono<Void> registrarFuente(Long idFuente);
}
