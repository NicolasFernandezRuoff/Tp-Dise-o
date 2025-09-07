package ar.edu.utn.frba.dds.metaMapa.services.impl.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IHechoConsensuadoRepository;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.hechos.IHechoService;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.HechoMapper;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

// Facade para simplificar el uso de obtener hechos por coleccion en una sola interfaz
@Service
public class HechosProvider {
    private final IHechoService hechoService;
    private final IHechoConsensuadoRepository hechoConsensuadoRepository;

    public HechosProvider(IHechoService hechoService,
                          IHechoConsensuadoRepository hechoConsensuadoRepository) {
        this.hechoService = hechoService;
        this.hechoConsensuadoRepository = hechoConsensuadoRepository;
    }

    public Mono<List<HechoOutputDTO>> findAllHechos(Coleccion c) {
        return this.findHechosPerFuente(c.getFuentes())
                    .flatMapMany(Flux::fromIterable)
                    .map(HechoMapper::toDomain)
                    .filter(c::hechoCumpleCriterio)
                    .map(HechoMapper::toDTO)
                    .collectList();
    }

    public Mono<List<HechoOutputDTO>> findHechosPerFuente(List<Fuente> fuentes) {
        return Flux.fromIterable(fuentes)
                .flatMap(f -> this.hechoService.findHechosByFuente(f.getId(), f.getTipoFuente()))
                .collectList();
    }

    public Flux<Hecho> findHechosConsensuados(Long idColeccion) {
        return this.hechoConsensuadoRepository.findByColeccion(idColeccion)
                .flatMapMany(Flux::fromIterable)
                .flatMap(h ->
                        this.hechoService.findById(h.getHecho().getId()));
    }

}
