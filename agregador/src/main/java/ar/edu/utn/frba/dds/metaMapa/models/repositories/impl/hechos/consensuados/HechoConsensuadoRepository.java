package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.hechos.consensuados;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoConsensuado;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IHechoConsensuadoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.List;


public class HechoConsensuadoRepository implements IHechoConsensuadoRepository {
    private static final Logger logger = LoggerFactory.getLogger(HechoConsensuadoRepository.class);
    private HashMap<String, List<HechoConsensuado>> hechosConsensuadosPorColeccion = new HashMap<>();

    @Override
    public Mono<HechoConsensuado> save(HechoConsensuado hechoConsensuado) {
        return Mono.fromCallable(() -> {
            return hechoConsensuado;
        });
    }

    @Override
    public Flux<Long> findAllIdsByColeccion_Id(Long idColeccion) {
        return null;
    }

    @Override
    public Mono<Void> deleteAllByColeccion_Id(Long idColeccion){
        return null;
    }

    @Override
    public Mono<List<HechoConsensuado>> saveAll(List<HechoConsensuado> hechosConsensuados) {
        return null;
    }


}
