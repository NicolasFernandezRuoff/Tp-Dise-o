package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.fuentes;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IFuenteRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
@Profile("memory")
public class FuenteRepository implements IFuenteRepository {
    private Map<Long, Fuente> fuentes = new HashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    @Override
    public Mono<Fuente> save(Fuente fuente) {
        Long id = idGenerator.getAndIncrement();
        fuentes.put(id, fuente);
        return Mono.just(fuente);
    }

    @Override
    public Mono<Fuente> findById(Long id) {
        return Mono.justOrEmpty(fuentes.get(id));
    }

    @Override
    public Mono<List<Fuente>> findAll() {
        return Mono.justOrEmpty(fuentes.values().stream().collect(Collectors.toList()));
    }

    @Override
    public Mono<Fuente> findByTipoOrigenAndIdFuenteExterna(OrigenHecho tipo, Long id) {
        return Mono.just(Objects.requireNonNull(fuentes.values()
                .stream()
                .filter(f -> f.getTipoFuente().equals(tipo)
                        && f.getIdFuenteExterna().equals(id))
                .findFirst()
                .orElse(null)));
    }

    @Override
    public Flux<Fuente> findAllByIdFuenteExternaIn(Collection<Long> ids,
                                           OrigenHecho tipoOrigen){
        return null;
    };
}
