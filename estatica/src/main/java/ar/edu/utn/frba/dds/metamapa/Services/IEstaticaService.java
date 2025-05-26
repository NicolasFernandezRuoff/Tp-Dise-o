package ar.edu.utn.frba.dds.metamapa.Services;

import ar.edu.utn.frba.dds.metamapa.DTOs.HechoOutputDTO;
import ar.edu.utn.frba.dds.metamapa.exceptions.ArchivoInvalidoException;

import java.time.LocalDateTime;
import java.util.List;

public interface IEstaticaService {
    List<HechoOutputDTO> obtenerHechosPorFuente(Integer id, LocalDateTime updateAt);
    List<HechoOutputDTO> obternerTodosLosHechosDeEstatica(LocalDateTime updateAt);
    String agregarPath(String path) throws ArchivoInvalidoException;
}
