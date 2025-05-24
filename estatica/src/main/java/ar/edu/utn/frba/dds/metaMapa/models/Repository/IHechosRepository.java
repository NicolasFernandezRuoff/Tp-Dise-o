package ar.edu.utn.frba.dds.metaMapa.models.Repository;

import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoOutputDTO;

import java.time.LocalDateTime;
import java.util.List;

public interface IHechosRepository {
    void guardarHechsoPorIdFuente(Integer id, List<HechoOutputDTO> hechos);
    List<HechoOutputDTO> hechosPorIdFuente(Integer id, LocalDateTime updateAt);
    boolean perteneceLaFuente(Integer idFuente);
}
