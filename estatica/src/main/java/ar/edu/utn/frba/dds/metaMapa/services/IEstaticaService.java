package ar.edu.utn.frba.dds.metaMapa.services;


import ar.edu.utn.frba.dds.metaMapa.models.MapperEstatica.dto.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.ArchivoInvalidoException;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;

public interface IEstaticaService {
    List<HechoDTO> obtenerHechosPorFuente(Long id, LocalDateTime updateAt);
    List<HechoDTO> obternerTodosLosHechosDeEstatica(LocalDateTime updateAt);
    String agregarPath(String path);
    Mono<Void> pushBaseFuente(Long idFuente, String path) throws ArchivoInvalidoException;
}
