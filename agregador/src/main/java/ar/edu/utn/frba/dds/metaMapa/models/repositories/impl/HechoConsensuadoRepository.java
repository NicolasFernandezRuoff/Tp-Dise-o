package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl;



import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoConsensuado;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IHechoConsensuadoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

@Repository
public class HechoConsensuadoRepository implements IHechoConsensuadoRepository {

    // Aca iriía la persistencia en vez del map
    private HashMap<String, List<HechoConsensuado>> hechosConsensuadosPorColeccion = new HashMap<>();

    public Mono<HechoConsensuado> save(HechoConsensuado hechoConsensuado){
        String uuid = hechoConsensuado.getIdColeccion();

        List<HechoConsensuado> lista = hechosConsensuadosPorColeccion.getOrDefault(uuid, new ArrayList<>());
        lista.add(hechoConsensuado);

        hechosConsensuadosPorColeccion.put(uuid, lista);
        return Mono.just(hechoConsensuado);
    }

    public Mono<List<HechoConsensuado>> findByColeccion(String coleccion){
        List <HechoConsensuado> hechosConsensuados = hechosConsensuadosPorColeccion.get(coleccion).stream().collect(toList());
        return Mono.just(hechosConsensuados);
    }

    public Mono<Set<Long>> findIdsByColeccion(String handle){
        return Mono.just(hechosConsensuadosPorColeccion
                .get(handle)
                .stream()
                .map(h -> h.getIdHecho())
                .collect(Collectors.toSet()));
    }

}
