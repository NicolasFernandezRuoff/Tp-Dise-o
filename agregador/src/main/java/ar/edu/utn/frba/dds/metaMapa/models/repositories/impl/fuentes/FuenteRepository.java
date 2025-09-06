package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.fuentes;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteHashCode;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IFuenteRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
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
    public Mono<Fuente> findByFuenteHashCode(FuenteHashCode fuenteHashCode) {
        return Mono.justOrEmpty(fuentes.values().stream().filter(
                f -> f.getTipoFuente().equals(fuenteHashCode.getOrigen())
                && f.getId().equals(fuenteHashCode.getIdFuente())
        ).findFirst());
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
    public Mono<Long> getLastIdEstatica() {
        return Mono.just((
                fuentes.values().stream()
                        .filter(f -> f.getTipoFuente().equals(OrigenHecho.ESTATICA))
                        .count()
                ));
    }
}
