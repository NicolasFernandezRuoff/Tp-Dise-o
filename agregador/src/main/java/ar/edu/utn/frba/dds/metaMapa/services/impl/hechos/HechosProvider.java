package ar.edu.utn.frba.dds.metaMapa.services.impl.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteHashCode;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoHashCode;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IHechoConsensuadoRepository;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IColeccionService;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.hechos.IHechoService;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.hechos.IHechosProvider;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.ColeccionMapper;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.HechoMapper;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

// Facade para simplificar el uso de obtener hechos por coleccion en una sola interfaz
@Service
public class HechosProvider implements IHechosProvider {
    private final IColeccionService coleccionService;
    private final IHechoService hechoService;
    private final IHechoConsensuadoRepository hechoConsensuadoRepository;

    public HechosProvider(IColeccionService coleccionService,
                          IHechoService hechoService,
                          IHechoConsensuadoRepository hechoConsensuadoRepository) {
        this.coleccionService = coleccionService;
        this.hechoService = hechoService;
        this.hechoConsensuadoRepository = hechoConsensuadoRepository;
    }

    @Override
    public Mono<List<HechoDTO>> findAllHechos(String idColeccion) {
        return this.coleccionService.getColeccion(idColeccion)
                .map(ColeccionMapper::toDomain)
                .flatMap(c ->
                        this.findHechosPerFuente(c.getFuentes())
                                .flatMapMany(Flux::fromIterable)
                                .map(HechoMapper::toDomain)
                                .filter(c::hechoCumpleCriterio)
                                .map(HechoMapper::toDTO)
                                .collectList());
    }

    private Mono<List<HechoDTO>> findHechosPerFuente(List<Fuente> fuentes) {
        return Flux.fromIterable(fuentes)
                .flatMap(f -> this.hechoService.findHechosByFuente(f.getId(), f.getTipoFuente()))
                .flatMapIterable(list -> list) // Aplana cada List<HechoDTO> en elementos individuales
                .collectList();
    }

    public Flux<HechoDTO> findHechosConsensuados(String idColeccion) {
        return this.hechoConsensuadoRepository.findByColeccion(idColeccion)
                .flatMapMany(Flux::fromIterable)
                .flatMap(h ->
                        this.hechoService.findHechoByHechoKey(
                                new HechoHashCode(h.getIdHecho(),
                                new FuenteHashCode(h.getOrigenHecho(), h.getIdFuente()))))
                .map(HechoMapper::toDTO);
    }

}
