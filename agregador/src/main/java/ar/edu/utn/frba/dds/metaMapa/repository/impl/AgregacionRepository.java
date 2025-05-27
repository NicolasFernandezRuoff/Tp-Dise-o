package ar.edu.utn.frba.dds.metaMapa.repository.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.excepciones.ColeccionNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.repository.IColeccionRepository;
import ar.edu.utn.frba.dds.metaMapa.repository.IHechoRepository;
import ar.edu.utn.frba.dds.metaMapa.repository.IAgregacionRepository;
import reactor.core.publisher.Mono;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.FuenteKey;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import java.util.*;

import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Repository;


@Repository
public class AgregacionRepository implements IAgregacionRepository {
    private final IColeccionRepository coleccionRepository;
    private final IHechoRepository hechoRepository;

    private final AtomicLong idGenerator = new AtomicLong(1); // Generador de ID para las colecciones

    public AgregacionRepository(IColeccionRepository coleccionRepository,
                                IHechoRepository hechoRepository) {
        this.coleccionRepository = coleccionRepository;
        this.hechoRepository = hechoRepository;
    }

    @Override
    public Mono<Hecho> save(Hecho hecho) {
        return this.coleccionRepository.save(hecho); // Retornamos el hecho monificado
    }

    @Override
    public Mono<List<Hecho>> findByFuenteKeys(List<FuenteKey> fuentesKeys){
        return this.coleccionRepository.findHechosByFuenteKeys(fuentesKeys);
    }

    public Mono<Coleccion> findColeccionById(Long id) {
        return this.coleccionRepository.findById(id);
    }

    @Override
    public Mono<List<Hecho>> findAll(){
        return this.hechoRepository.findAll();
    }

}
