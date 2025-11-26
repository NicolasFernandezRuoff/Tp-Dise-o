package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.hechos.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IHechoRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
@Profile("memory")
public class HechoRepository implements IHechoRepository {
    private final AtomicLong idGenerator = new AtomicLong(1);
    private final Map<Long, Hecho> hechosPorClave = new HashMap<>();

    public Mono<Hecho> findByFuenteAndIdPorFuente(Fuente fuente, Long idPorFuente) {return null;}

    @Override
    public Mono<Hecho> saveHecho(Hecho hecho) {
        if (hecho.getId() != null && hechosPorClave.containsKey(hecho.getId())) {
            hechosPorClave.put(hecho.getId(), hecho); // Actualiza existente
            return Mono.just(hecho);
        }

        Long id = idGenerator.getAndIncrement();
        hecho.setId(id);
        hechosPorClave.put(id, hecho);
        return Mono.just(hecho);
    }

    @Override
    public Mono<Void> delete(Long id) {
        Hecho hechoEncontrado = hechosPorClave.get(id); // Implícitamente, se calcula el hashcode
        hechoEncontrado.setEliminado(true);
        return Mono.empty();
    }

    @Override
    public Mono<Void> setEliminadoTrue(Long id) {
        return null;
    }

    @Override
    public Mono<Hecho> findById(Long id) {
        return Mono.justOrEmpty(hechosPorClave.get(id));
    }

    @Override
    public Flux<Hecho> findAll(Specification<Hecho> specs, int page, int size) {
        List<Hecho> hechosBuscados = hechosPorClave.values().stream().collect(Collectors.toList());
        return null;
    }

    @Override
    public Flux<Hecho> findAll(Specification<Hecho> specs) {
        return null;
    }

    @Override
    public Flux<Hecho> saveAll(List<Hecho> hechos) {
        return null;
    }

    @Override
    public Flux<Hecho> findAll() { return null; }

    @Override
    public Mono<Page<Hecho>> findAllPaged(Specification<Hecho> specs, Pageable page) { return null; }
}


