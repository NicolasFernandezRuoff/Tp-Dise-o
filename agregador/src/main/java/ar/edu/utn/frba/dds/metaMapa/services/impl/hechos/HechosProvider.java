package ar.edu.utn.frba.dds.metaMapa.services.impl.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.hechos.consensuados.AdapterJpaHechoConsensuadoRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IHechoConsensuadoRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IHechoRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

// Facade para simplificar el uso de obtener hechos por coleccion en una sola interfaz
@Service
public class HechosProvider {
    private final IHechoRepository hechoRepository;
    private final AdapterJpaHechoConsensuadoRepository hechoConsensuadoRepository;

    public HechosProvider(IHechoRepository hechoRepository,
                          AdapterJpaHechoConsensuadoRepository hechoConsensuadoRepository) {
        this.hechoRepository = hechoRepository;
        this.hechoConsensuadoRepository = hechoConsensuadoRepository;
    }

    public Mono<List<Hecho>> findAllHechos(Coleccion c) {
        return this.findHechosPerFuente(c.getFuentes())
                    .flatMapMany(Flux::fromIterable)
                    .filter(c::hechoCumpleCriterio)
                    .collectList();
    }

    public Mono<List<Hecho>> findHechosPerFuente(List<Fuente> fuentes) {
        return Flux.fromIterable(fuentes)
                .flatMap(f -> this.hechoRepository
                        .findByFuente_Id(f.getId())
                        .flatMapMany(Flux::fromIterable))
                .collectList();
    }

    public Flux<Hecho> findHechosConsensuados(Long idColeccion) {

        return this.hechoConsensuadoRepository.findAllByColeccion_Id(idColeccion)
                .flatMapMany(Flux::fromIterable)
                .flatMap(h ->
                        this.hechoRepository.findById(h.getHecho().getId()));
    }

}
