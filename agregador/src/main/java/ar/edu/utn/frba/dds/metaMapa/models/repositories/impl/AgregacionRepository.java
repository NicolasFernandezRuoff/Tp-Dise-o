package ar.edu.utn.frba.dds.metaMapa.repository.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.keys.HechoKey;
import ar.edu.utn.frba.dds.metaMapa.repository.IColeccionRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IHechoRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IFuenteRepository;
import ar.edu.utn.frba.dds.metaMapa.repository.IAgregacionRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import java.util.*;

import org.springframework.stereotype.Repository;


@Repository
public class AgregacionRepository implements IAgregacionRepository {
    private final IColeccionRepository coleccionRepository;
    private final IHechoRepository hechoRepository;
    private final IFuenteRepository fuenteRepository;

    public AgregacionRepository(IColeccionRepository coleccionRepository,
                                IHechoRepository hechoRepository,
                                IFuenteRepository fuenteRepository) {
        this.coleccionRepository = coleccionRepository;
        this.hechoRepository = hechoRepository;
        this.fuenteRepository = fuenteRepository;
    }

//    @Override
//    public Mono<Hecho> saveHecho(Hecho hecho) {
//        return this.hechoRepository.save(hecho); // Retornamos el hecho monificado
//    }

    @Override
    public Mono<Fuente> saveFuente(Fuente fuente) {
        return this.fuenteRepository.save(fuente);
    }

    @Override
    public Mono<List<Fuente>> findAllFuentes() {
        return this.fuenteRepository.findAll();
    }

    @Override
    public Mono<List<Hecho>> findHechosPerCollection(String idColeccion) {
        return coleccionRepository.getFuentesById(idColeccion)
                .flatMapMany(Flux::fromIterable)
                .flatMap(fuente ->
                        hechoRepository.findHechosByFuente(fuente.getId(), fuente.getTipoFuente())
                                .flatMapMany(Flux::fromIterable) // convierte a Flux<Hecho>
                )
                .collectList(); // Mono<List<Hecho>>
    }

    @Override
    public Mono<Coleccion> findColeccionById(String id) {
        return this.coleccionRepository.findById(id);
    }

    @Override
    public Mono<List<Hecho>> findAllHechos(){
        return this.hechoRepository.findAll();
    }

    @Override
    public Mono<Hecho> findHechoByID(HechoKey claveHecho) {
        return Mono.empty();
    }
}
