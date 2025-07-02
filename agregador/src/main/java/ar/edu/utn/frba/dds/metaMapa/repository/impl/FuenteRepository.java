package ar.edu.utn.frba.dds.metaMapa.repository.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.repository.IFuenteRepository;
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
        System.out.println("Entra la fuente: " + fuente.getId() + "- " + fuente.getTipoFuente());
        Long id = idGenerator.getAndIncrement();
        fuentes.put(id, fuente);
        return Mono.just(fuente);
    }

    @Override
    public Mono<Fuente> findById(Long idFuente) {
        return Mono.just(fuentes.get(idFuente)); // En el service se evalúa si es nulo o no para lanzar exceptions perso
    }

    @Override
    public Mono<List<Fuente>> findAll() {
        return Mono.just(fuentes.values().stream().collect(Collectors.toList()));
    }
}
