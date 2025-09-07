package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.hechos.consensuados;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoConsensuado;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IHechoConsensuadoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;


import java.util.*;

import static java.util.stream.Collectors.toList;

@Repository
@Profile("memory")
public class HechoConsensuadoRepository implements IHechoConsensuadoRepository {
    private static final Logger logger = LoggerFactory.getLogger(HechoConsensuadoRepository.class);
    private HashMap<String, List<HechoConsensuado>> hechosConsensuadosPorColeccion = new HashMap<>();


    public Mono<HechoConsensuado> save(HechoConsensuado hechoConsensuado) {
        return Mono.fromCallable(() -> {
            return hechoConsensuado;
        });
    }

    public Mono<List<HechoConsensuado>> findAllByColeccion_Id(Long idColeccion) {
        List <HechoConsensuado> hechosConsensuados = hechosConsensuadosPorColeccion.get(idColeccion).stream().collect(toList());
        return Mono.justOrEmpty(hechosConsensuados);
    }


}
