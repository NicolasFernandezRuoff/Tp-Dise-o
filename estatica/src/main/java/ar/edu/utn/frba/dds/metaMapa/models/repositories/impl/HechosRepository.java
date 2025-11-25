package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl;


import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IHechosRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Repository
public class HechosRepository implements IHechosRepository {
    private final static Logger log = LoggerFactory.getLogger(HechosRepository.class);
    private final Map<Long, List<Hecho>> diccionarioHechosPorFuente = new HashMap<>();
    @Override
    public boolean perteneceLaFuente(Long idFuente){
        return diccionarioHechosPorFuente.containsKey(idFuente);
    }

    @Override
    public void guardarHechsoPorIdFuente(Long id, List<Hecho> hechos) {
        log.info("[Estática.HechosRepository] Guardando {} Hechos de la Fuente con ID: {}", hechos.size(), id);
        diccionarioHechosPorFuente.put(id, hechos);
    }

    @Override
    public List<Hecho> hechosPorIdFuente(Long id, LocalDateTime updateAt){
        List<Hecho> hechos = diccionarioHechosPorFuente.get(id);
        if (updateAt != null){
            return this.filtrarPorFecha(hechos, updateAt);
        }
        return diccionarioHechosPorFuente.get(id);
    }

    private  List<Hecho> filtrarPorFecha(List<Hecho> hechos, LocalDateTime updatedAt) {
        if (updatedAt == null)
            return hechos;
        else
            return hechos.stream().filter(h -> h.getUpdateAt().isAfter(updatedAt)).toList();
    }
}