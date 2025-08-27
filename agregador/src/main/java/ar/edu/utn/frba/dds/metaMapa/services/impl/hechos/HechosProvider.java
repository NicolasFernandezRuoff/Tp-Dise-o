package ar.edu.utn.frba.dds.metaMapa.services.impl.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IColeccionService;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.hechos.IHechoService;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.hechos.IHechosProvider;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

// Facade para simplificar el uso de obtener hechos por coleccion en una sola interfaz
@Service
public class HechosProvider implements IHechosProvider {
    private IColeccionService coleccionService;
    private IHechoService hechoService;

    public HechosProvider(IColeccionService coleccionService,
                          IHechoService hechoService) {
        this.coleccionService = coleccionService;
        this.hechoService = hechoService;
    }

    @Override
    public Mono<List<HechoDTO>> findAllHechos(String idColeccion) {
        return this.coleccionService.getColeccion(idColeccion)
                .flatMap(c -> this.findHechosPerFuente(c.getFuentes()));
    }

    private Mono<List<HechoDTO>> findHechosPerFuente(List<Fuente> fuentes) {
        return Flux.fromIterable(fuentes)
                .flatMap(f -> this.hechoService.findHechosByFuente(f.getId(), f.getTipoFuente()))
                .flatMapIterable(list -> list) // Aplana cada List<HechoDTO> en elementos individuales
                .collectList();
    }

}
