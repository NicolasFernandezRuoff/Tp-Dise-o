package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteHashCode;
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
    private Map<FuenteHashCode, Fuente> fuentes = new HashMap<>();

    @Override
    public Mono<Fuente> save(Fuente fuente) {
        FuenteHashCode id = new FuenteHashCode(fuente.getTipoFuente(), fuente.getId());
        fuentes.put(id, fuente);
        return Mono.just(fuente);
    }

    @Override
    public Mono<Fuente> findByFuenteHashCode(FuenteHashCode fuenteHashCode) {
        return Mono.just(fuentes.get(fuenteHashCode)); // En el service se evalúa si es nulo o no para lanzar exceptions perso
    }

    @Override
    public Mono<List<Fuente>> findAll() {
        return Mono.just(fuentes.values().stream().collect(Collectors.toList()));
    }
}
