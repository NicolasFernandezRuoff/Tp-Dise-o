package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteHashCode;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoHashCode;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IHechoRepository;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class HechoRepository implements IHechoRepository {
    private final AtomicLong idGenerator = new AtomicLong(1);
    private final Map<Long, Hecho> hechosPorClave = new HashMap<>();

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
    public Mono<Hecho> findById(Long id) {
        return Mono.justOrEmpty(hechosPorClave.get(id));
    }

    @Override
    public Mono<Hecho> findByHechoKey(HechoHashCode hechokey) {
        return Mono.justOrEmpty(
                this.hechosPorClave.values().stream().filter(
                        h -> h.getIdFuente().equals(hechokey.getFuenteKey().getIdFuente())
                        && h.getOrigen().equals(hechokey.getFuenteKey().getOrigen())
                        && h.getId().equals(hechokey.getIdHecho()))
                        .findFirst()
                );
    }

    @Override
    public Mono<List<Hecho>> findAll() {
        List<Hecho> hechosBuscados = hechosPorClave.values().stream().collect(Collectors.toList());
        return Mono.justOrEmpty(hechosBuscados);
    }

    @Override
    public Mono<Hecho> findByTitle(String titulo) {
        List<Hecho> hechosBuscados = hechosPorClave.values().stream().collect(Collectors.toList());
        Hecho hechoBuscado = hechosBuscados.stream()
                .filter(h -> h.getTitulo().equals(titulo))
                .findFirst()
                .orElse(null);
        if(hechoBuscado == null) {
            return Mono.empty();
        }
        return Mono.justOrEmpty(hechoBuscado);
    }

    @Override
    public Mono<List<Hecho>> findHechosByFuente(Long idFuente, OrigenHecho origen) {
        List<Hecho> hechos = hechosPorClave.values()
                .stream()
                .filter(h ->
                        h.getIdFuente().equals(idFuente) &&
                        h.getOrigen().equals(origen)
                        )
                .collect(Collectors.toList());
        return Mono.just(hechos);
    }

}


