package ar.edu.utn.frba.dds.metaMapa.services.impl.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.CriterioDePertenencia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IHechoConsensuadoRepository;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.hechos.IHechosConsensuadosService;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public class HechosConsensuadosService implements IHechosConsensuadosService {
    private final IHechoConsensuadoRepository hechoConsensuadoRepository;

    public HechosConsensuadosService(IHechoConsensuadoRepository hechoConsensuadoRepository) {
        this.hechoConsensuadoRepository = hechoConsensuadoRepository;
    }
    public Mono<List<HechoDTO>> findHechosConsensuados(String idColeccion, List<String> criteriosPertenencia) {
            return Mono.empty();
    }

//    public Mono<List<HechoDTO>> findHechosConsensuados(String idColeccion,
//                                                       ModoNavegacion modo,
//                                                       List<String> criteriosString) {
//        // ToDo: crear un Factory de criterio que filtre según los parametros que llegan por la query con switch y cases
//        List<CriterioDePertenencia> criteriosPertenencia = CriterioFactory.crearCriterios(criteriosString); //
//        return this.hechoConsensuadoRepository.findByColeccion(idColeccion)
//                .flatMapMany(Flux::fromIterable)
//                .flatMap(h -> h); // ToDo
//    }
}
