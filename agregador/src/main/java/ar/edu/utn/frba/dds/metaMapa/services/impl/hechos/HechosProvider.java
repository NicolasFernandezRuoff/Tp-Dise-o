package ar.edu.utn.frba.dds.metaMapa.services.impl.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteHashCode;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoHashCode;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IHechoConsensuadoRepository;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.hechos.IHechoProvider;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.hechos.IHechoService;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.HechoMapper;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

// Facade para simplificar el uso de obtener hechos por coleccion en una sola interfaz
@Service
public class HechosProvider implements IHechoProvider {
    private final IHechoService hechoService;
    private final IHechoConsensuadoRepository hechoConsensuadoRepository;

    public HechosProvider(IHechoService hechoService,
                          IHechoConsensuadoRepository hechoConsensuadoRepository) {
        this.hechoService = hechoService;
        this.hechoConsensuadoRepository = hechoConsensuadoRepository;
    }

    @Override
    public Mono<List<HechoDTO>> findAllHechos(Coleccion c) {
        return this.findHechosPerFuente(c.getFuentes())
                    .flatMapMany(Flux::fromIterable)
                    .map(HechoMapper::toDomain)
                    .filter(c::hechoCumpleCriterio)
                    .map(HechoMapper::toDTO)
                    .collectList();
    }

    @Override
    public Mono<List<HechoDTO>> findHechosPerFuente(List<Fuente> fuentes) {
        return Flux.fromIterable(fuentes)
                .flatMap(f -> this.hechoService.findHechosByFuente(f.getId(), f.getTipoFuente()))
                .collectList();
    }

    // ToDo: chequear la union de hechos
    @Override
    public Flux<Hecho> findHechosConsensuados(String idColeccion) {
        return this.hechoConsensuadoRepository.findByColeccion(idColeccion)
                .flatMapMany(Flux::fromIterable)
                .flatMap(h ->
                        this.hechoService.findHechoByHechoKey(
                                new HechoHashCode(h.getIdHecho(),
                                new FuenteHashCode(h.getOrigenHecho(), h.getIdFuente()))));
    }

}
