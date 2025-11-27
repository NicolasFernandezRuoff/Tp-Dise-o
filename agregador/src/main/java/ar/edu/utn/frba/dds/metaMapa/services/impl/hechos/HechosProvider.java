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

    public Flux<Hecho> findAllHechos(Coleccion c, Specification<Hecho> specs, Integer page, Integer size) {
        if (page == null || size == null) {
            return this.findHechosPerFuente(c.getFuentes(), specs)
                    .filter(c::hechoCumpleCriterio);
        }


        return this.findHechosPerFuente(c.getFuentes(), specs, page, size)
                .filter(c::hechoCumpleCriterio);
    }


    public Flux<Hecho> findHechosPerFuente(List<Fuente> fuentes, Specification<Hecho> specs, int page, int size) {
        if (fuentes == null || fuentes.isEmpty()) {
            return Flux.empty();
        }

        List<Long> ids = fuentes.stream()
                .map(Fuente::getId)
                .toList();

        Specification<Hecho> specFuentes = (root, query, cb) ->
                root.get("fuente").get("id").in(ids);

        Specification<Hecho> specFinal = specs.and(specFuentes);

        return this.hechoRepository.findAll(specFinal, page, size);
    }

    public Flux<Hecho> findHechosPerFuente(List<Fuente> fuentes, Specification<Hecho> specs) {
        if (fuentes == null || fuentes.isEmpty()) {
            return Flux.empty();
        }

        List<Long> ids = fuentes.stream().map(Fuente::getId).toList();

        Specification<Hecho> specFuentes = (root, query, cb) ->
                root.get("fuente").get("id").in(ids);

        Specification<Hecho> specFinal = specs.and(specFuentes);

        return this.hechoRepository.findAll(specFinal);
    }

    public Flux<Hecho> findHechosConsensuados(Long idColeccion, Specification<Hecho> specs, int page, int size) {
        return hechoConsensuadoRepository.findAllIdsByColeccion_Id(idColeccion)
                .collectList()
                .flatMapMany(ids -> {
                    if (ids.isEmpty())
                        return Flux.empty();

                    Specification<Hecho> specIds = (root, query, cb) -> root.get("id").in(ids);
                    Specification<Hecho> finalSpec = specs.and(specIds);

                    return hechoRepository.findAll(finalSpec, page, size);
                });
    }

    public Mono<HechoOutputDTO> findHechoById(Long idHecho) {
        return hechoRepository.findById(idHecho)
                .map(HechoMapper::toDTO);
    }

}
