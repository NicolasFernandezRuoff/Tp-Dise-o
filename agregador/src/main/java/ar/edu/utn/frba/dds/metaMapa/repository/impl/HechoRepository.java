package ar.edu.utn.frba.dds.metaMapa.repository.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.FuenteKey;
import ar.edu.utn.frba.dds.metaMapa.models.keys.HechoKey;
import ar.edu.utn.frba.dds.metaMapa.repository.IHechoRepository;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class HechoRepository implements IHechoRepository {
    private final AtomicLong idGenerator = new AtomicLong(1);
    private final Map<HechoKey, Hecho> hechosPorClave = new HashMap<>();

    // ToDo: spam detector
    // ToDo: ver el DAO vs Repository, esperar que respondan los nachos

    @Override
    public Mono<Hecho> save(Hecho hecho) {
        HechoKey hechoKey = new HechoKey(
                hecho.getId(),
                new FuenteKey(
                        hecho.getOrigen(),
                        hecho.getIdFuente()));
        hechosPorClave.put(hechoKey, hecho); // Implícitamente, se crea el hashcode y se inserta);
        //System.out.println("\nID:" + hecho.getId() + "/ " + hecho.getTitulo() + "/ " + hecho.getDescripcion() + "/ " + hecho.getFechaAlta() + "/ " + hecho.getCategoria() + "/ " + hecho.getIdFuente() + "/" + hecho.getOrigen() + "/ " + hecho.getFechaAcontecimiento());
        return Mono.just(hecho);
    }

    @Override
    public Mono<Void> delete(HechoKey hechoKey) {
        Hecho hechoEncontrado = hechosPorClave.get(hechoKey); // Implícitamente, se calcula el hashcode
        hechoEncontrado.setEliminado(true);
        return Mono.empty();
    }

    @Override
    public Mono<Hecho> findByHechoKey(HechoKey hechokey) {
        Hecho hechoBuscado = hechosPorClave.get(hechokey);
        return Mono.just(hechoBuscado);
    }

    @Override
    public Mono<List<Hecho>> findAll() {
        List<Hecho> hechosBuscados = hechosPorClave.values().stream().collect(Collectors.toList());
        System.out.println("Cantidad de hechos guardados: "+hechosBuscados.size());
        return Mono.just(hechosBuscados);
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
//NOOOOOOOOOOOO asi sos

        return Mono.just(hechoBuscado);
    }

}


