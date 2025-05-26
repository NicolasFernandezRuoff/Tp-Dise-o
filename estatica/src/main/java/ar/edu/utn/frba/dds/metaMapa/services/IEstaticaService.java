package ar.edu.utn.frba.dds.metaMapa.services;

import ar.edu.utn.frba.dds.MetaMapa.DTOs.HechoOutputDTO;
import ar.edu.utn.frba.dds.MetaMapa.exceptions.ArchivoInvalidoException;

import java.time.LocalDateTime;
import java.util.List;

public interface IEstaticaService {
    List<HechoOutputDTO> obtenerHechosPorFuente(Integer id, LocalDateTime updateAt);
    List<HechoOutputDTO> obternerTodosLosHechosDeEstatica(LocalDateTime updateAt);
    String agregarPath(String path) throws ArchivoInvalidoException;
}
