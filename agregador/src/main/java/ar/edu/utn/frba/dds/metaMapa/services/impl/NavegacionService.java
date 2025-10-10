package ar.edu.utn.frba.dds.metaMapa.services.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.FactoryCriterio;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.FiltrosDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.HechoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IColeccionRepository;
import ar.edu.utn.frba.dds.metaMapa.services.impl.hechos.HechosProvider;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.HechoMapper;
import org.springframework.stereotype.Service;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.CriterioDePertenencia;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.INavegacionService;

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

    // ToDo: ver de arreglar logica repetida
    @Override
    public Mono<List<HechoOutputDTO>> findHechosConsensuados(Long idColeccion, FiltrosDTO filtros) {
        CriterioDePertenencia criterioConjunto = FactoryCriterio.crear(filtros);
        return this.hechosProvider.findHechosConsensuados(idColeccion)
                .filter(criterioConjunto::cumpleCriterio)
                .map(HechoMapper::toDTO)
                .collectList();
    }

    // @Override
    // public Flux<HechoOutputDTO>  findHechosIrrestrictos(Long idColeccion, FiltrosDTO filtros) {
    //     CriterioDePertenencia criterioConjunto = FactoryCriterio.crear(filtros);
    //      return this.coleccionRepository.findById(idColeccion)
    //         .flatMapMany(c -> this.hechosProvider.findAllHechos(c) 
    //                 .flatMapMany(Flux::fromIterable)                 
    //                 .filter(c::hechoCumpleCriterio)                 
    //                 .map(HechoMapper::toDTO)                       
    //         );

    // }


    @Override
    public Mono<List<HechoOutputDTO>> findHechosIrrestrictos(Long idColeccion, FiltrosDTO filtros) {
        CriterioDePertenencia criterioConjunto = FactoryCriterio.crear(filtros);

        return this.coleccionRepository.findById(idColeccion)
                .flatMap(c -> {
                    c.setCriterioDePertenencia(criterioConjunto);
                    return this.hechosProvider.findAllHechos(c)
                            .flatMapMany(Flux::fromIterable)
                            .filter(c::hechoCumpleCriterio)
                            .map(HechoMapper::toDTO)
                            .collectList();
                });
    }

}


