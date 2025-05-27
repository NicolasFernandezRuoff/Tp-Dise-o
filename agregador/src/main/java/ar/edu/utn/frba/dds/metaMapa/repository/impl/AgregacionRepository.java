package ar.edu.utn.frba.dds.metaMapa.repository.impl;

import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.repository.IColeccionRepository;
import ar.edu.utn.frba.dds.metaMapa.repository.IAgregacionRepository;
import reactor.core.publisher.Mono;
import ar.edu.utn.frba.dds.metaMapa.hechos.Hecho;
import java.util.*;

import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;


@Repository
public class AgregacionRepository implements IAgregacionRepository {
    private final IColeccionRepository coleccionRepository;

    private final AtomicLong idGenerator = new AtomicLong(1); // Generador de ID para las colecciones

    public AgregacionRepository(IColeccionRepository coleccionRepository) {
        this.coleccionRepository = coleccionRepository;
    }

    @Override
    public Mono<Hecho> save(Hecho hecho) {
        return this.coleccionRepository.save(hecho); // Retornamos el hecho monificado
    }

    @Override
    public Mono<List<Hecho>> findAllColecciones(){
        //TODO
        Long idHarcodeado = 1L;
        return this.coleccionRepository.obtenerHechosPorColeccion(idHarcodeado);
    }

}
