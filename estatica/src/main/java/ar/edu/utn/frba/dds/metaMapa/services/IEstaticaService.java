package ar.edu.utn.frba.dds.metaMapa.services;

import ar.edu.utn.frba.dds.MetaMapa.exceptions.ArchivoInvalidoException;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoOutputDTO;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;

public interface IEstaticaService {
    List<HechoOutputDTO> obtenerHechosPorFuente(Integer id, LocalDateTime updateAt);
    List<HechoOutputDTO> obternerTodosLosHechosDeEstatica(LocalDateTime updateAt);
    Integer agregarPath(String path) throws ArchivoInvalidoException;
}
