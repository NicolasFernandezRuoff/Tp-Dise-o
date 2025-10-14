package ar.edu.utn.frba.dds.metaMapa.services.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.FactoryFiltros;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Filtro.Filtro;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.FiltrosDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IColeccionRepository;
import ar.edu.utn.frba.dds.metaMapa.services.impl.hechos.HechosProvider;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.INavegacionService;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.HechoMapper;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.util.List;

@Service
public class NavegacionService implements INavegacionService {
    private final HechosProvider hechosProvider;
    private final IColeccionRepository coleccionRepository;

    public NavegacionService(HechosProvider hechosProvider,
                             IColeccionRepository coleccionRepository) {
        this.hechosProvider = hechosProvider;
        this.coleccionRepository = coleccionRepository;
    }

    @Override
    public Mono<List<HechoOutputDTO>> findHechosConsensuados(Long idColeccion, FiltrosDTO filtros) {
        Specification<Hecho> specs = FactoryFiltros.crearFiltro(filtros);

        return this.hechosProvider.findHechosConsensuados(idColeccion, specs)
                .filter(filtroConjunto::cumpleFiltro)
                .map(HechoMapper::toDTO)
                .collectList();
    }

    @Override
    public Mono<List<HechoOutputDTO>> findHechosIrrestrictos(Long idColeccion, FiltrosDTO filtros) {
        Specification<Hecho> specs = FactoryFiltros.crearFiltro(filtros);

        return this.coleccionRepository.findByIdWithCriterios(idColeccion)
                .flatMap(c -> {
                    //c.setCriterioDePertenencia(criterioConjunto);
                    return this.hechosProvider.findAllHechos(c, specs)
                            .flatMapMany(Flux::fromIterable)
                            .filter(c::hechoCumpleCriterio)
                            .map(HechoMapper::toDTO)
                            .collectList();
                });
    }

    @Override
    public Mono<HechoOutputDTO> findHechoById(Long idHecho) {
        return hechosProvider.findHechoById(idHecho);
    }
}


