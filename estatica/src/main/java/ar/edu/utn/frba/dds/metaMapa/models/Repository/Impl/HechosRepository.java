package ar.edu.utn.frba.dds.metaMapa.models.Repository.Impl;

import ar.edu.utn.frba.dds.metaMapa.models.Repository.IHechosRepository;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoOutputDTO;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Repository
public class HechosRepository implements IHechosRepository {
    private final Map<Integer, List<HechoOutputDTO>> diccionarioHehosPorFuente = new HashMap<>();

    @Override
    public boolean perteneceLaFuente(Integer idFuente){
        return diccionarioHehosPorFuente.containsKey(idFuente);
    }

    @Override
    public void guardarHechsoPorIdFuente(Integer id, List<HechoOutputDTO> hechos){
        diccionarioHehosPorFuente.put(id, hechos);
    }

    @Override
    public List<HechoOutputDTO> hechosPorIdFuente(Integer id, LocalDateTime updateAt){
        List<HechoOutputDTO> hechos = diccionarioHehosPorFuente.get(id);
        if (updateAt != null){
            return this.filtrarPorFecha(hechos, updateAt);
        }
        return diccionarioHehosPorFuente.get(id);
    }

    private  List<HechoOutputDTO> filtrarPorFecha(List<HechoOutputDTO> hechos, LocalDateTime updatedAt) {
        if (updatedAt == null)
            return hechos;
        else
            return hechos.stream().filter(h -> h.getUpdatedAt().isAfter(updatedAt)).toList();
    }
}
