package ar.edu.utn.frba.dds.metaMapa.services;

import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.exceptions.ArchivoInvalidoException;
import java.time.LocalDateTime;
import java.util.List;

public interface IEstaticaService {
    List<HechoDTO> obtenerHechosPorFuente(Long id, LocalDateTime updateAt);
    List<HechoDTO> obternerTodosLosHechosDeEstatica(LocalDateTime updateAt);
    String agregarPath(String path) throws ArchivoInvalidoException;
}
