package ar.edu.utn.frba.dds.metaMapa.models.repository.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.repository.IHechosRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Repository
public class HechosRepository implements IHechosRepository {
    private final Map<Long, List<Hecho>> diccionarioHehosPorFuente = new HashMap<>();

    @Override
    public boolean perteneceLaFuente(Long idFuente){
        return diccionarioHehosPorFuente.containsKey(idFuente);
    }

    @Override
    public void guardarHechsoPorIdFuente(Long id, List<Hecho> hechos){
        diccionarioHehosPorFuente.put(id, hechos);
    }

    @Override
    public List<Hecho> hechosPorIdFuente(Long id, LocalDateTime updateAt){
        List<Hecho> hechos = diccionarioHehosPorFuente.get(id);
        if (updateAt != null){
            return this.filtrarPorFecha(hechos, updateAt);
        }
        return diccionarioHehosPorFuente.get(id);
    }

    private  List<Hecho> filtrarPorFecha(List<Hecho> hechos, LocalDateTime updatedAt) {
        if (updatedAt == null)
            return hechos;
        else
            return hechos.stream().filter(h -> h.getUpdateAt().isAfter(updatedAt)).toList();
    }
}
