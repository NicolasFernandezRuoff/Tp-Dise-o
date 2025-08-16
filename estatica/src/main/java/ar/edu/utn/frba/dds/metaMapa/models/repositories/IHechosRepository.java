package ar.edu.utn.frba.dds.metaMapa.models.repositories;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;


import java.time.LocalDateTime;
import java.util.List;

public interface IHechosRepository {
    void guardarHechsoPorIdFuente(Long id, List<Hecho> hechos);
    List<Hecho> hechosPorIdFuente(Long id, LocalDateTime updateAt);
    boolean perteneceLaFuente(Long idFuente);
}
