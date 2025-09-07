package ar.edu.utn.frba.dds.metaMapa.services.impl.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IHechoConsensuadoRepository;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.hechos.IHechosConsensuadosService;
import reactor.core.publisher.Mono;

import java.util.List;

public class HechosConsensuadosService implements IHechosConsensuadosService {
    private final IHechoConsensuadoRepository hechoConsensuadoRepository;

    public HechosConsensuadosService(IHechoConsensuadoRepository hechoConsensuadoRepository) {
        this.hechoConsensuadoRepository = hechoConsensuadoRepository;
    }
    public Mono<List<HechoOutputDTO>> findHechosConsensuados(String idColeccion, List<String> criteriosPertenencia) {
            return Mono.empty();
    }

}
