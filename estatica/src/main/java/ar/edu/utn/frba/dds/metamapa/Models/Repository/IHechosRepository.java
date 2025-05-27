package ar.edu.utn.frba.dds.metaMapa.models.repository;

import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoDTO;


import java.time.LocalDateTime;
import java.util.List;

public interface IHechosRepository {
    void guardarHechsoPorIdFuente(Long id, List<HechoDTO> hechos);
    List<HechoDTO> hechosPorIdFuente(Long id, LocalDateTime updateAt);
    boolean perteneceLaFuente(Long idFuente);
}
