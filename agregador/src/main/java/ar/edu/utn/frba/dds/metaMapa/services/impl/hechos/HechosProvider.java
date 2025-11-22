package ar.edu.utn.frba.dds.metaMapa.services.impl.hechos;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.AlreadyCancelled;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.hechos.consensuados.AdapterJpaHechoConsensuadoRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IHechoConsensuadoRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IHechoRepository;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.HechoMapper;
import org.springframework.data.jpa.domain.Specification;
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

    public Mono<List<Hecho>> findAllHechos(Coleccion c, Specification<Hecho> specs) {
        return this.findHechosPerFuente(c.getFuentes(), specs)
                    .flatMapMany(Flux::fromIterable)
                    .filter(c::hechoCumpleCriterio)
                    .collectList();
    }

    public Mono<List<Hecho>> findHechosPerFuente(List<Fuente> fuentes, Specification<Hecho> specs) {
        if (fuentes == null || fuentes.isEmpty()) {
            return Mono.just(List.of());
        }

        List<Long> ids = fuentes.stream()
                .map(Fuente::getId)
                .toList();

        System.out.println("[HechosProvider] Buscando hechos con fuentes IDs: " + ids);
        fuentes.forEach(f -> System.out.println("  - Fuente ID=" + f.getId() + ", tipoFuente=" + f.getTipoFuente() + ", idExterno=" + f.getIdFuenteExterna()));

        Specification<Hecho> specFuentes = (root, query, cb) ->
                root.get("fuente").get("id").in(ids);

        Specification<Hecho> specFinal = specs.and(specFuentes);

        return this.hechoRepository.findAll(specFinal)
                .doOnNext(hechos -> System.out.println("[HechosProvider] Encontrados " + hechos.size() + " hechos en BD para fuentes " + ids));
    }

    public Flux<Hecho> findHechosConsensuados(Long idColeccion, Specification<Hecho> specs) {
        return hechoConsensuadoRepository.findAllIdsByColeccion_Id(idColeccion)
                .collectList()
                .flatMapMany(ids -> {
                    if (ids.isEmpty())
                        return Flux.empty();

                    Specification<Hecho> specIds = (root, query, cb) ->
                            root.get("id").in(ids);
                    Specification<Hecho> specFinal = specs.and(specIds);

                    return hechoRepository.findAll(specFinal)
                            .flatMapMany(Flux::fromIterable);
                });
    }

    public Mono<HechoOutputDTO> findHechoById(Long idHecho) {
        return hechoRepository.findById(idHecho)
                .map(HechoMapper::toDTO);
    }

}
